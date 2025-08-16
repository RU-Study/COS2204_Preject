const editId = new URLSearchParams(window.location.search).get('id');

// Todo: ตรวจสอบการ Login
(async () => {
  try {
  
    const authResponse = await fetch('../authService', {
      method: 'POST',
      body: new URLSearchParams({
        func: 'checkAuth',
        roles: 'เจ้าของร้าน'
      })
    });
  
    // Todo: ตรวจสอบการ Login
    const { status: authStatus, message: authMessage, name: userName, role: userRole, timestamp } = await authResponse.json();
    
    if (authStatus === 'error') {
      
      if (authMessage === 'Authentication fail') {
        window.location = '../login.html';
      } else {
        throw new Error(authMessage);
      }
  
      return;
    }
  
    // Todo: เช็คว่าเป็น edit form ไหม
  
    if (editId) {
      const menuResponse = await fetch('../memberService', {
        method: 'POST',
        body: new URLSearchParams({
          func: 'getMember',
          id: editId
        })
      });

      const data = await menuResponse.json();
      const { status: menuStatus, message: menuMessage, data: { idCard, name, surname, tel } } = data;
      
      if (menuStatus === 'error') { throw new Error(menuMessage); }
      
      // Todo: Set HTML page 
      $('#formHead').html('ฟอร์มแก้ไขข้อมูลสมาชิก');
      $('#idCard').val(formatIdCard(idCard)).attr('disabled', true);
      $('#name').val(name);
      $('#surname').val(surname);
      $('#tel').val(formatTel(tel));
    }
  
    // Todo: Gen page
    genNavbar(userName, userRole, timestamp, '../', 2, 1);
    $('#body').removeClass('hidden');

  } catch (error) {
    
    console.error(error);

    if (error.message == 'Authentication fail') {
      window.location = '../login.html'
    }
    
    new ModalAlert({ 
      title: `Error: ${error.message}`,
      errorColor: true,
      onConfirm: () => window.location.reload()
    }).show();
  }
})();

// Todo: จัดรูปแบบเลขบัตรปชช.
function formatIdCard(val) {
  let value = val.toString().replace(/[^0-9]/g, '');
  let formattedValue = '';
  
  for (let i = 0; i < value.length; i++) {
    
    if (i === 1 || i === 5 || i === 10 || i === 12) {
      formattedValue += '-';
    }

    formattedValue += value[i];
  }

  return formattedValue.substring(0, 17);
}

// Todo: จัดรูปแบบเบอรโทร
function formatTel(val) {
  let value = val.toString().replace(/[^0-9]/g, '');
  let formattedValue = '';
  
  for (let i = 0; i < value.length; i++) {
    if (i === 3 || i === 6) {
      formattedValue += '-';
    }
    formattedValue += value[i];
  }

  return formattedValue.substring(0, 12);
}

// Todo: ส่งฟอร์ม
$('#memberForm').submit(function (e) { 
  e.preventDefault();
  const setWarning = (id, text) => $(id).siblings().eq(1).text(text);
  
  const idCard = $('#idCard').val().split('-').join('');
  const name = $('#name').val();
  const surname = $('#surname').val();
  const tel = $('#tel').val().split('-').join('');
  let status = true;

  setWarning('#idCard', '');
  setWarning('#name', '');
  setWarning('#surname', '');
  setWarning('#tel', '');

  if (idCard.length < 13) {
    setWarning('#idCard', `** ป้อนเลขประจำตัว ปชช. อีก ${13 - idCard.length} หลัก`);
    status = false;
  }

  if (!name) {
    setWarning('#name', '** ป้อนชื่อของพนักงาน');
    status = false;
  }

  if (!surname) {
    setWarning('#surname', '** ป้อนนามสกุลของพนักงาน');
    status = false;
  }

  if (tel.length < 10) {
    setWarning('#tel', `** ป้อนเบอร์โทรอีก ${10 - tel.length} หลัก`);
    status = false;
  } else if (!/^0[689]/.test(tel)) {
    setWarning('#tel', 'รูปแบบเบอร์โทรไม่ถูกต้อง');
    status = false;
  }  

  if (status) {
    new ModalAlert({
      title: `กำลัง${editId ? 'อัปเดต' : 'บันทึก'}ข้อมูลสมาชิก`,
      text: 'กรุณารอสักครู่',
      isLoading: true,
      closeButton: false,
      isMobileCenter: true
    }).show();
    
    const data = new URLSearchParams({
      idCard: idCard,
      name: name,
      surname: surname,
      tel: tel
    });
    
    if (!editId) {
      // Todo: เพิ่มพนักงาน

      data.append('func', 'addMember');
      addMember(data);
      
    } else {
      // Todo: อัปเดตข้อมูลพนักงาน
      
      data.append('func', 'updateMember');
      data.append('id', editId);

      updateEmployee(data);
    }
  }
});

// Todo: สมัครสมาชิก
function addMember(data) {
  fetch('../memberService', {
    method: 'POST',
    body: data
  })
  .then(response => response.json())
  .then(response => {
    console.log(response);
    
    const { status, message } = response;

    if (status === 'error') {
      throw new Error(message);
    }

    $('#memberForm').trigger('reset');
      
    new ModalAlert({
      title: 'เพิ่มสมาชิกแล้ว',
      confirmBtnText: 'ปิด',
      onConfirm: () => modalAlert.close(),
    }).show();
  })
  .catch(error => {
    console.error(error);

    new ModalAlert({ 
      title: 'สมัครสมาชิกไม่สำเร็จ',
      text: `Error: ${error.message}`,
      errorColor: true,
      confirmButton: false,
      cancelButton: true
    }).show();
  });
}

// Todo: อัปเดตข้อมูลสมาชิก
function updateEmployee(data) {
  fetch('../memberService', {
    method: 'POST',
    body: data
  })
  .then(response => response.json())
  .then(response => {
    console.log(response);
    
    if (response.status === 'error') {
      throw new Error(response.message);
    }

    window.location = './';
    
  })
  .catch(error => {
    console.error(error);

    new ModalAlert({ 
      title: 'อัปเดตข้อมูลสมาชิกไม่สำเร็จ',
      text: `Error: ${error.message}`,
      errorColor: true,
    }).show();
  });
}