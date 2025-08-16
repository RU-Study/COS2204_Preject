// Todo: ตรวจสอบการ Login
fetch('../empService', { 
  method: 'POST', 
  body: new URLSearchParams({
    func: 'getAllEmp'
  }) 
})
.then((response) => response.json())
.then((response) => {
  
  const { status, name, role, timestamp, data } = response;
  
  if (status !== 'error') {
    
    let thead = `
      <tr class="bg-zinc-950">
        <th class="bg-zinc-950" width="180px">เลขประจำตัว</th>
        ${role === 'เจ้าของร้าน' ? `<td width="210px">เลขบัตรปชช.</td>` : ''}
        <td width="250px" class="text-start">ชื่อ</td>
        <td width="250px" class="text-start">นามสกุล</td>
        <td width="170px">เบอร์โทร</td>
        <td width="70px">อายุ</td>
        <td width="130px">ตำแหน่ง</td>
        ${role === 'เจ้าของร้าน' ? `<td width="120px">เงินเดือน</td>` : ''}
        <td width="80px">แก้ไข</td>
        ${role === 'เจ้าของร้าน' ? `<td width="80px">ลบ</td>` : ''}
      </tr>
    `;

    $('#employees').width(role === 'เจ้าของร้าน' ? 1540 : 1130);
    $('#employees thead').html(thead);

    genTable(data, role);
    genNavbar(name, role, timestamp, '../', 3, 0);
    
    $('#body').removeClass('hidden');

  } else {
    throw new Error(response.message);
  }
})
.catch((error) => {
  console.error(error);

  if (error.message == 'Authentication fail') {
    window.location = '../login.html'
  }
  
  new ModalAlert({ 
    title: `Error: ${error.message}`,
    errorColor: true,
    onConfirm: () => window.location.reload()
  }).show();
});

function genTable(data, role) {
  let tbody = data.map(employee => {
    const { id, idCard, name: empName, surname, tel, bDay, role: empRole, salary, me } = employee;
    const age = new Date().getFullYear() - new Date(bDay).getFullYear();
    
    return `
      <tr>
        <th>${id.replace(/(\w)(\d{5})(\d{4})/, "$1-$2-$3")}</th>
        ${role === 'เจ้าของร้าน' ? `<td>${idCard.replace(/(\w)(\d{4})(\d{5})(\d{2})(\d{1})/, "$1-$2-$3-$4-$5")}</td>` : ''}
        <td class="text-start">${empName}</td>
        <td class="text-start">${surname}</td>
        <td>${tel.replace(/(\d{3})(\d{3})(\d{4})/, "$1-$2-$3")}</td>
        <td>${age}</td>
        <td>${empRole}</td>
        ${role === 'เจ้าของร้าน' ? `<td>฿${salary.replace(/\B(?=(\d{3})+(?!\d))/g, ',')}</td>` : ''}
        <td>
          <a class="btn btn-sm btn-circle btn-warning" href="form.html?id=${id}">
            <i class="fa-regular fa-pen-to-square"></i>
          </a>
        </td>
        ${role === 'เจ้าของร้าน' ? `
          <td>
            <div class="btn btn-sm btn-circle btn-error ${me ? 'hidden' : ''}" onclick="confirmDel('${id}', '${empName}', '${surname}')">
              <i class="fa-regular fa-trash-can"></i>
            </div>
          </td>
        ` : ''}
      </tr>
    `;
  }).join('');

  $('#employees tbody').html(tbody);
}

function confirmDel(id, name, surname) {
  new ModalAlert({
    title: 'ยันยันการลบรายชื่อ',
    text: `คุณต้องการลบข้อมูลของ คุณ${name} ${surname} ใช่หรือไม่`,
    confirmBtnText: 'ลบรายชื่อ',
    onConfirm: () => del(id),
    cancelButton: true,
    cancelBtnText: 'ไม่ใช่',
  }).show();
}

function del(id) {
  LoadingModal.fire('กำลังลบรายชื่อ');

  fetch('../empService', {
    method: 'POST',
    body: new URLSearchParams({
      func: 'deleteEmp',
      id: id,
    })
  })
  .then(response => response.json())
  .then(response => {
    const { status, role, data } = response;

    if (status === 'error') {
      throw new Error(response.message);
    }
    
    new ModalAlert({ 
      title: 'ลบรายชื่อแล้ว',
      confirmBtnText: 'ตกลง',
    }).show();

    genTable(data, role);

  })
  .catch(error => {
    new ModalAlert({ 
      title: 'ลบรายชื่อไม่สำเร็จ',
      text: error.message,
      errorColor: true
    }).show();

    console.error(error);
  });
}