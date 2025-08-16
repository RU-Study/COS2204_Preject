// Todo: ตรวจสอบการ Login
fetch('../menuService', { 
  method: 'POST', 
  body: new URLSearchParams({
    func: 'getAllMenu'
  }) 
})
.then((response) => response.json())
.then((response) => {
  
  const { status, name, role, timestamp, data } = response;
  
  if (status !== 'error') {
    
    genTable(data);
    genNavbar(name, role, timestamp, '../', 1, 0);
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
  
  let tbody = data.map(({ id, name: menuName, img, options }, i) => {
    let optionsName = '', prices = '';

    options.forEach(option => {
      const { name: optName, price } = option;
      
      optionsName += `<div class="my-3">${optName}</div>`;
      prices += `<div class="my-3">฿${price}</div>`;
    });

    return tr = `
      <tr>
        <td>${i + 1}</td>
        <th class="text-start">${menuName}</th>
        <td>
          <img src="${(img) ? `data:image/jpeg;base64,${img}` : '../img/no-img_menu.png'}" alt="${menuName}" class="mx-auto" style="max-width: 150px;" />
        </td>
        <td class="text-start">${optionsName}</td>
        <td>${prices.toString().replace(/\B(?=(\d{3})+(?!\d))/g, ',')}</td>
        <td>
          <a class="btn btn-circle btn-warning" href="form.html?id=${id}">
            <i class="fa-regular fa-pen-to-square text-lg"></i>
          </a>
        </td>
        <td>
          <div class="btn btn-circle btn-error" onclick="confirmDel('${id}', '${menuName}')">
            <i class="fa-regular fa-trash-can text-xl"></i>
          </div>
        </td>
      </tr>
    `;

  }).join();

  $('#menu tbody').html(tbody);
}

function confirmDel(id, name) {
  new ModalAlert({
    title: 'ยืนยันการลบเมนู',
    text: `คุณต้องการลบเมนู "${name}" ใช่หรือไม่`,
    confirmBtnText: 'ลบเมนู',
    onConfirm: () => del(id),
    cancelButton: true,
    cancelBtnText: 'ไม่ใช่',
  }).show();
}

function del(id) {
  LoadingModal.fire('กำลังลบเมนู');

  fetch('../menuService', {
    method: 'POST',
    body: new URLSearchParams({
      func: 'deleteMenu',
      id: id,
    })
  })
  .then(response => response.json())
  .then(response => {
    const { status, data } = response;

    if (status === 'error') {
      throw new Error(response.message);
    }

    new ModalAlert({ 
      title: 'ลบเมนูแล้ว',
      confirmBtnText: 'ตกลง',
    }).show();

    genTable(data);

  })
  .catch(error => {
    new ModalAlert({ 
      title: 'ลบเมนูไม่สำเร็จ',
      text: error.message,
      errorColor: true
    }).show();

    console.error(error);
  });
}