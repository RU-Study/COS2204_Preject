const editId = new URLSearchParams(window.location.search).get('id');
let imgBase64 = '';
let menuOption = [];
let menuOptionLength = 0;
const setWarning = (id, text) => $($(id).siblings()[1]).text(text);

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
      const menuResponse = await fetch('../menuService', {
        method: 'POST',
        body: new URLSearchParams({
          func: 'getMenu',
          id: editId
        })
      });

      const data = await menuResponse.json();
      const { status: menuStatus, message: menuMessage, menuName, img, options } = data;
      
      if (menuStatus === 'error') { throw new Error(menuMessage); }
      
      // Todo: Set HTML page 
      $('title').html('ฟอร์มแก้ไขเมนู | ระบบจัดการร้านค้า');
      $('#formHead').html('ฟอร์มแก้ไขเมนู');

      $('#name').val(menuName);

      if (img) {
        imgBase64 =  `data:image/jpeg;base64,${img}`;
        $('#imageShow img').attr('src', imgBase64);
        $('#imageShow').removeClass('hidden');
      }
      
      menuOption = options.map(option => ({ ...option, status: 'D' }));
      genMenuOptions();
    }
  
    // Todo: Gen page
    genNavbar(userName, userRole, timestamp, '../', 1, 1);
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

// Todo: แสดงรูปภาพที่เลือก
function showImage() {
  const file = $('#img')[0].files[0];
  
  if (file && file.type.startsWith('image/')) {
    const reader = new FileReader();
      
    reader.onload = (e) => {
      imgBase64 = e.target.result;
      $('#imageShow img').attr('src', e.target.result);
      $('#imageShow').removeClass('hidden');
    };
    reader.readAsDataURL(file);
    
  } else {
    
    if (file && !file.type.startsWith('image/')) {
      $('#img').val('');
      setWarning('#img', '** กรุณาเลือกไฟล์รูปภาพ');
    }

    imgBase64 = '';
    $('#imageShow').addClass('hidden');
    $('#imageShow img').attr('src', '');
  }
}

function deleteImg() {
  new ModalAlert({ 
    title: 'ต้องการลบรูปภาพใช่หรือไม่',
    confirmButton: true,
    confirmBtnText: 'ใช่',
    cancelButton: true,
    onConfirm: () => {
      imgBase64 = '';
    
      $('#img').val('');
      $('#imageShow').addClass('hidden');
      $('#imageShow img').attr('src', '');
      modalAlert.close();
    }
  }).show();
}

// Todo: ตัวเลือกเมนู
// ? Option status ~ D: Default,  N: New,  U: Update,  R: Remove
function openOptionForm(index) {
  const body = `
    <div>
      <label for="optionName" class="text-xl">ชื่อตัวเลือก</label>
      <input 
        type="text" 
        class="mt-2 input input-bordered w-full" 
        id="optionName" 
        placeholder="ชื่อตัวเลือก"
        list="optionList"
        value="${(index != undefined) ? menuOption[index].name : ''}"
        ${(index != undefined && editId) ? 'readonly' : ''}
      />
      <p class="mt-2 text-red-500 text italic"></p>
    </div>

    <div>
      <label for="price" class="text-xl">ราคา</label>
      <input 
        type="text" 
        class="mt-2 input input-bordered w-full" 
        id="price" 
        placeholder="ราคา"
        oninput="this.value = this.value.replace(/[^0-9]/g, '')"
        maxlength="6"
        value="${(index != undefined) ? menuOption[index].price : ''}"
      />
      <p class="mt-2 text-red-500 text italic"></p>
    </div>
  `;

  new ModalAlert({
    title: (index != undefined) ? 'ฟอร์มแก้ไขตัวเลือกเมนู' : 'ฟอร์มเพิ่มตัวเลือกเมนู',
    confirmButton: true,
    confirmBtnText: (index != undefined) ? 'แก้ไขตัวเลือก' : 'เพิ่มตัวเลือก',
    onConfirm: (index != undefined) ? () => editOption(index) : () => addOption(),
    body: body,
  }).show();  
}

function validOption() {
  const optionName = $('#optionName').val();
  const price = $('#price').val();
  let status = true;

  setWarning('#optionName', '');
  setWarning('#price', '');

  if (!optionName) {
    setWarning('#optionName', '** ป้อนชื่อตัวเลือกของเมนู');
    status = false;
  }

  if (!price) {
    setWarning('#price', '** ป้อนราคา');
    status = false;
  }

  return {
    status: status,
    name: optionName,
    price: price,
  };
}

function addOption() {
  const { status, name, price } = validOption();
  
  if (status) {
    menuOption.push({
      name: name,
      price: price,
      status: 'N'
    });

    modalAlert.close();
    genMenuOptions();
    $('#optionName').val('');
    $('#price').val('');
  }
}

function editOption(index) {
  const { status, name, price } = validOption();
  const { name: oldName, price: oldPrice, status: optStatus } = menuOption[index];

  if (status && (name !== oldName || price !== oldPrice)) {
    menuOption[index] = {
      name: name,
      price: price,
      status: optStatus !== 'N' ? 'U' : 'N'
    };
  }

  modalAlert.close();
  genMenuOptions();
  $('#optionName').val('');
  $('#price').val('');
}

function delOption(index) {
  if (!editId || menuOption[index].status === 'N') {
    menuOption.splice(index, 1);
  } else {
    menuOption[index].status = 'R';
  }

  genMenuOptions();
}

function genMenuOptions() {
  let length = 0;

  const html = menuOption.map(({name, price, status}, index) => {
    if (status != 'R') {
      length++;
      
      return `
        <div class="card bg-base-200 shadow-xl">
          <div class="card-body p-5">
            <p class="text-blue-400 text-lg">Option: ${name}</p>
            <p class="text-blue-300">Price: ฿${price.toString().replace(/\B(?=(\d{3})+(?!\d))/g, ',')}</p>
  
            <div class="mt-5 card-actions">
              <div class="btn btn-sm btn-outline btn-warning" onclick="openOptionForm(${index})">
                <i class="fa-regular fa-pen-to-square"></i>
              </div>
              <div class="btn btn-sm btn-outline btn-error" onclick="delOption(${index})">
                <i class="fa-regular fa-trash-can"></i>
              </div>
            </div>
  
          </div>
        </div>
      `;
    }
  }).join('');
  
  $('#menuOption').html(html);
  menuOptionLength = length;
}

// Todo: send form
$('#menuForm').submit(function (e) { 
  e.preventDefault();
  
  const name = $('#name').val();
  let status = true;
  
  setWarning('#name', '');

  if (!name) {
    setWarning('#name', '** กรุณาป้อนชื่อเมนู');
    status = false;
  }

  if (menuOptionLength <= 0) {
    $('#menuAlert').html('** กรุณาเพิ่มตัวเลือกอย่างน้อย 1 อัน');
    status = false;
  }

  if (status) {
    LoadingModal.fire(`กำลัง${editId ? 'อัปเดต' : 'บันทึก'}เมนู`);
    
    const data = new URLSearchParams({
      name: name,
      options: JSON.stringify(menuOption)
    });

    if (imgBase64) {
      data.append('img', imgBase64.split(',')[1]);
    }

    if (!editId) {
      // Todo: เพิ่มเมนู

      data.append('func', 'addMenu');
      addMenu(data);
      
    } else {
      // Todo: แก้ไชเมนู
      
      data.append('func', 'updateMenu');
      data.append('id', editId);

      updateMenu(data);
    }
  }

});

function addMenu(data) {
  fetch('../menuService', {
    method: 'POST',
    body: data
  })
  .then(response => response.json())
  .then(response => {
    console.log(response);
    
    if (response.status === 'error') {
      throw new Error(response.message);
    }

    // Todo: reset form
    menuOption = [];
    imgBase64 = '';

    $('#imageShow').addClass('hidden');
    $('#imageShow img').attr('src', '');
    $('#menuForm').trigger('reset');
    $('#menuOption').html('');

    new ModalAlert({
      title: 'เพิ่มเมนูแล้ว',
      onConfirm: () => modalAlert.close(),
    }).show();
    
  })
  .catch(error => {
    console.error(error);

    new ModalAlert({ 
      title: 'เพิ่มเมนูไม่สำเร็จ',
      text: error.message,
      errorColor: true
    }).show();
  });
}

function updateMenu(data) {
  fetch('../menuService', {
    method: 'POST',
    body: data
  })
  .then(response => response.json())
  .then(response => {
    
    if (response.status === 'error') {
      throw new Error(response.message);
    }

    window.location = './';
    
  })
  .catch(error => {
    console.error(error);

    new ModalAlert({ 
      title: 'อัปเดตข้อมูลเมนูไม่สำเร็จ',
      text: error.message,
      errorColor: true
    }).show();
  });
}