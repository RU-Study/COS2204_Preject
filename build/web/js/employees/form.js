const editId = new URLSearchParams(window.location.search).get('id');

// Todo: ตรวจสอบการ Login
(async () => {
  try {
  
    const authResponse = await fetch('../authService', {
      method: 'POST',
      body: new URLSearchParams({
        func: 'checkAuth',
        roles: 'ผู้จัดการ, เจ้าของร้าน'
      })
    });
  
    // Todo: ตรวจสอบการ Login
    const { status: authStatus, message: authMessage, name: empName, role: empRole, timestamp } = await authResponse.json();
    
    if (authStatus === 'error') {
      
      if (authMessage === 'Authentication fail') {
        window.location = '../login.html';
      } else {
        throw new Error(authMessage);
      }
  
      return;
    }
  
    if (empRole === "เจ้าของร้าน") {
      const roleOption = `
        <label class="flex items-center gap-2">
          <input 
            type="radio" 
            name="role" 
            class="radio radio-primary"
            value="ผู้จัดการ" 
          /> ผู้จัดการ
        </label>
  
        <label class="flex items-center gap-2">
          <input 
            type="radio" 
            name="role" 
            class="radio radio-primary"
            value="เจ้าของร้าน" 
          /> เจ้าของร้าน
        </label>
      `;
  
      $('#optRoles').append(roleOption);
    }
  
    // Todo: เช็คว่าเป็น edit form ไหม
    if (editId) {
      const empResponse = await fetch('../empService', {
        method: 'POST',
        body: new URLSearchParams({
          func: 'getEmp',
          id: editId
        })
      });

      const data = await empResponse.json();
      const { status: editStatus, message: editMessage, data: { idCard, name, surname, tel, bDay, role, salary } } = data;
      
      if (editStatus === 'error') { 
        if (editMessage === 'You don\'t have permission to access') {
          window.location = "./";
        }
        
        throw new Error(editMessage); 
      }
      
      $('#idCard').val(formatIdCard(idCard));
      $('#name').val(name);
      $('#surname').val(surname);
      $('#tel').val(formatTel(tel));
      $('#bDay').val(bDay);
      $(`input[name="role"][value="${role}"]`).prop('checked', true);
      $('#formHead').html('ฟอร์มแก้ไข้ข้อมูลพนักงาน');
      $('#modalHead').html('กำลังอัปเดทข้อมูล');
      $('title').html('ฟอร์มอัปเดทข้อมูล | ระบบจัดการร้านค้า');
      $('#salary').val(salary);

    }
  
    // Todo: Gen page
    genNavbar(empName, empRole, timestamp, '../', 3, 1);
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

// Todo: send form
$('#employeeForm').submit(function (e) {
  e.preventDefault();

  const setWarning = (id, text) => $(id).siblings().eq(1).text(text);
  
  const idCard = $('#idCard').val().split('-').join('');
  const name = $('#name').val();
  const surname = $('#surname').val();
  const tel = $('#tel').val().split('-').join('');
  const bDay = $('#bDay').val();
  const salary = $('#salary').val();
  const role = $('input[name="role"]:checked').val();
  let status = true;

  setWarning('#idCard', '');
  setWarning('#name', '');
  setWarning('#surname', '');
  setWarning('#tel', '');
  setWarning('#bDay', '');
  setWarning('#salary', '');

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

  if (!/^0[689]/.test(tel)) {
    setWarning('#tel', 'รูปแบบเบอร์โทรไม่ถูกต้อง');
    status = false;
  } else if (tel.length < 10) {
    setWarning('#tel', `** ป้อนเบอร์โทรอีก ${10 - tel.length} หลัก`);
    status = false;
  }
  
  if (!bDay) {
    setWarning('#bDay', '** ป้อน ว/ด/ป เกิดของพนักงาน');
    status = false;
  }

  if (!salary) {
    setWarning('#salary', '** ป้อนเงินเดือน');
    status = false;
  }

  if (status) {
    LoadingModal.fire(`กำลัง${editId ? 'อัปเดต' : 'บันทึก'}ข้อมูลพนักงาน`);
    
    const data = new URLSearchParams({
      idCard: idCard,
      name: name,
      surname: surname,
      tel: tel,
      bDay: bDay,
      salary: salary,
      role: role
    });
    
    if (!editId) {
      // Todo: เพิ่มพนักงาน

      data.append('func', 'addEmp');
      addEmployee(data);
      
    } else {
      // Todo: อัปเดตข้อมูลพนักงาน
      
      data.append('func', 'updateEmp');
      data.append('id', editId);

      updateEmployee(data);
    }
  }
});

// Todo: เพิ่มพนักงาน
function addEmployee(data) {
  fetch('../empService', {
    method: 'POST',
    body: data
  })
  .then(response => response.json())
  .then(response => {
    
    if (response.status !== 'error') {
      const { id, password, role } = response;
      const result = [ id, password, role ];
      let html = ``;

      ['เลขประจำตัว', 'รหัสผ่าน', 'ตำแหน่ง'].forEach((head, i) => {
        html += `
          <div class="text-lg md:text-xl text-blue-400 text-end">${head} :</div>
          <div class="text-lg md:text-xl">${result[i]}</div>
        `;
      });

      $('#employeeForm').trigger('reset');
      
      new ModalAlert({
        title: 'เพิ่มพนักงานแล้ว',
        body: `<div class="grid grid-cols-2 gap-4">${html}</div>`,
        confirmBtnText: 'ปิด',
      }).show();

    } else {
      throw new Error(response.message);
    }
    
  })
  .catch(error => {
    console.error(error);

    new ModalAlert({ 
      title: 'เพิ่มพนักงานไม่สำเร็จ',
      text: error.message,
      errorColor: true
    }).show();
  });
}

// Todo: อัปเดตข้อมูลพนักงาน
function updateEmployee(data) {
  fetch('../empService', {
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
      title: 'อัปเดตข้อมูลพนักงานไม่สำเร็จ',
      text: `Error: ${error.message}`,
      errorColor: true,
    }).show();
  });
}