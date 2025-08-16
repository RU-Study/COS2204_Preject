// Todo: ตรวจสอบการ Login
fetch('../memberService', { 
  method: 'POST', 
  body: new URLSearchParams({
    func: 'getAllMember'
  }) 
})
.then((response) => response.json())
.then((response) => {
  
  const { status, name, role, timestamp, data } = response;
  
  if (status !== 'error') {

    genTable(data, role);
    genNavbar(name, role, timestamp, '../', 2, 0);
    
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

function genTable(data) {
  
  let tbody = data.map(member => {
    const { regisDate, idCard, name, surname, tel, point } = member;
    const d = new Date(regisDate);
    
    return `
      <tr>
        <td>${d.getDate()}/${d.getMonth() + 1}/${d.getFullYear() + 543}</td>
        <th>${idCard.replace(/(\w)(\d{4})(\d{5})(\d{2})(\d{1})/, "$1-$2-$3-$4-$5")}</th>
        <td class="text-start">${name}</td>
        <td class="text-start">${surname}</td>
        <td>${tel.replace(/(\d{3})(\d{3})(\d{4})/, "$1-$2-$3")}</td>
        <td>${point.toString().replace(/\B(?=(\d{3})+(?!\d))/g, ',')}</td>
        <td>
          <a class="btn btn-sm btn-circle btn-warning" href="form.html?id=${idCard}">
            <i class="fa-regular fa-pen-to-square"></i>
          </a>
        </td>
        <td>
          <div class="btn btn-sm btn-circle btn-error" onclick="confirmDel('${idCard}', '${name}', '${surname}')">
            <i class="fa-regular fa-trash-can"></i>
          </div>
        </td>
      </tr>
    `;
  }).join('');

  $('#member tbody').html(tbody);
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

  fetch('../memberService', {
    method: 'POST',
    body: new URLSearchParams({
      func: 'deleteMember',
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