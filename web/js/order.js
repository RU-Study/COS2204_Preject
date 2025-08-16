// Todo: ตรวจสอบการ Login
fetch('./orderService', { 
  method: 'POST', 
  body: new URLSearchParams({
    func: 'getOrderLog'
  }) 
})
.then((response) => response.json())
.then((response) => {
  
  const { status, name, role, timestamp, data } = response;
  console.log(data);
  
  if (status === 'error' || status === null) {
    throw new Error(response.message);
  }

  let html = data.map(order => {
    const { orderNum, date, empId, empName, empSurname, menuName, menuOption, quantity, price, totalPrice } = order;

    return `
      <tr>
        <td>${orderNum}</td>
        <td>${date}</td>
        <td>${empId}</td>
        <td class="text-start">${empName}</td>
        <td class="text-start">${empSurname}</td>
        <td class="text-start">${menuName}</td>
        <td class="text-start">${menuOption}</td>
        <td>${quantity}</td>
        <td>฿${price}</td>
        <td>฿${totalPrice}</td>
      </tr>
    `;
  }).join('');

  $('#order tbody').html(html);
  genNavbar(name, role, timestamp, './', 4);
  $('#body').show();
})
.catch((error) => {
  console.error(error);

  if (error.message == 'Authentication fail') {
    window.location = './login.html'
  }
  
  new ModalAlert({ 
    title: `Error: ${error.message}`,
    errorColor: true,
  }).show();
});