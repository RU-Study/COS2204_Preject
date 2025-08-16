// Todo: ตรวจสอบการ Login
fetch('./authService', {
  method: 'POST',
  body: new URLSearchParams({ func: 'checkAuth' })
})
.then(response => response.json())
.then(response => {
  const { status, name, role, timestamp, message } = response;

  if (status === 'error') {
    if (message === 'Authentication fail') {
      window.location = './login.html';
    } else {
      throw new Error(message);
    }
  }

  genNavbar(name, role, timestamp, './');
  $('#container').removeClass('hidden');
})
.catch(error => {
  console.error(error);

  if (error.message == 'Authentication fail') {
    window.location = './login.html'
  }
  
  new ModalAlert({ 
    title: `Error: ${error.message}`,
    errorColor: true,
    onConfirm: () => window.location.reload()
  }).show();
});

// Todo: ตรวจสอบรหัสผ่าน
function validPassword(password) {
  let status = [false, false, false];
  const elements = $('.validPassword').children();

  function updateStatus(pos, isValid) {
    const element = elements.eq(pos);
    
    if (isValid) {
      element.removeClass('text-red-500').addClass('text-green-500');
      element.children().eq(0).removeClass('fa-xmark').addClass('fa-check');
    } else {
      element.removeClass('text-green-500').addClass('text-red-500');
      element.children().eq(0).removeClass('fa-check').addClass('fa-xmark');
    }

    status[pos] = isValid;
  }

  status.forEach((_, index) => updateStatus(index, false));

  updateStatus(0, /[a-zA-Z]/.test(password));
  updateStatus(1, /\d/.test(password));
  updateStatus(2, password.length >= 8);

  return status.every(Boolean);
}

$('#changePassword').submit(function (e) { 
  e.preventDefault();
  
  const setWarning = (id, text) => $($(id).siblings()[1]).text(text);
  
  const oldPassword = $('#oldPassword').val();
  const newPassword = $('#newPassword').val();
  const confirmPassword = $('#confirmPassword').val();

  let status = true;
  
  setWarning('#oldPassword', '');
  setWarning('#newPassword', '');
  setWarning('#confirmPassword', '');

  
  if (!oldPassword) {
    setWarning('#oldPassword', '** กรุณาป้อนรหัสผ่านเดิม');
    status = false;
  }

  if (!validPassword(newPassword)) {
    setWarning('#newPassword', '** กรุณาป้อนรหัสผ่านให้ถูกตามรูปแบบ');
    status = false;
  }

  if (newPassword !== confirmPassword) {
    setWarning('#confirmPassword', '** รหัสผ่านไม่ตรงกัน');
    status = false;
  }

  if (status) {
    LoadingModal.fire('กำลังเปลี่ยนรหัสผ่าน');

    fetch('./authService', {
      method: 'POST',
      body: new URLSearchParams({
        func: 'changePassword',
        oldPassword: oldPassword,
        newPassword: newPassword
      })
    })
    .then(response => response.json())
    .then(response => {
      
      if (response.status === 'error') {
        throw new Error(response.message);
      }
      
      new ModalAlert({ 
        title: 'เปลี่ยนรหัสผ่านแล้ว',
        confirmBtnText: 'ย้อนกลับ',
        onConfirm: () => history.back()
      }).show();
      
    })
    .catch(error => {
      
      console.error(error);
  
      new ModalAlert({ 
        title: 'เปลี่ยนรหัสผ่านไม่สำเร็จ',
        text: error.message,
        errorColor: true
      }).show();
  
    });
  }
});