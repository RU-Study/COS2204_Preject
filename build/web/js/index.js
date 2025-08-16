let menuData = [];
let orders = [];
let paymentData = {
  total: 0,
  memberId: '-',
  usePoint: 0,
  discount: 0,
  sum: 0
};

const setWarning = (id, text) => $(id).siblings().eq(1).text(text);

// Todo: ตรวจสอบการ Login
fetch('./menuService', { 
  method: 'POST', 
  body: new URLSearchParams({
    func: 'getAllMenu'
  }) 
})
.then((response) => response.json())
.then((response) => {
  
  const { status, message, name, role, timestamp, data } = response;
  
  if (!status && status !== 'success') {
    throw new Error(message);
  }

  menuData = data;
  
  let html = data.map(({ name, img }, index) => `
      <div class="card w-full sm:w-60 bg-base-200 shadow-xl h-fit">
        <figure>
          <img
            src="${img != null ? `data:image/jpeg;base64,${img}` : './img/no-img_menu.png'}"
            alt="${name}"
            class="rounded-xl w-full" 
          />
        </figure>

        <div class="card-body p-5 flex gap-5">
          <div class="flex justify-between">
            <div class="text-white text-2xl">${name}</div>
          </div>

          <div class="btn btn-neutral" onclick="toggleOrderForm(${index})">เพิ่มเมนู</div>
        </div>

      </div>
    `
  ).join('');
  

  genNavbar(name, role, timestamp, './', 0);
  $('#menuCard').html(html);
  $('#body').removeClass('hidden');
    
})
.catch((error) => {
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

// Todo: เพิ่มลดจำนวนของเมนู
function reduce(element) {
  const valEle = $(element).parent().children().eq(1);
  const currentVal = Number(valEle.val());
  
  valEle.val((currentVal <= 1) ? 1 : currentVal - 1);
}

function increase(element) {
  const valEle = $(element).parent().children().eq(1);
  const currentVal = Number(valEle.val());
  
  if (currentVal < 99) {
    valEle.val(Number(currentVal) + 1);
  }
}

// Todo: รายการอาหาร / เครื่องดื่ม
function toggleOrderForm(index) {
  let form = `
    <div>
      <div class="text-xl">ตัวเลือก</div>
      
      <div class="my-4 grid grid-cols-2 md:grid-cols-3 gap-4">
  `;
  
  form += menuData[index].options.map(({name}, optIndex) => `
        <label class="flex items-center gap-2 cursor-pointer">
          <input 
            type="radio" 
            name="option" 
            class="radio radio-primary"
            ${optIndex === 0 ? 'checked' : ''}
            value="${optIndex}" 
          /> ${name}
        </label>
  `).join('');

  form += `
      </div>
    </div>

    <div>
      <div class="text-xl">จำนวน</div>

      <div class="my-4 flex justify-center gap-4">
        <div class="btn btn-circle btn-error" onclick="reduce(this)">
          <i class="fa-solid fa-minus"></i>
        </div>
        
        <input 
          class="input input-bordered w-20 max-w-xs text-center" 
          type="text"
          id="quantity"
          maxlength="2"
          placeholder="จำนวน"
          oninput="this.value = this.value.replace(/[^0-9]/g, '')"
          value="1"
        />
        
        <div class="btn btn-circle btn-success" onclick="increase(this)">
          <i class="fa-solid fa-plus"></i>
        </div>

      </div>

      <p class="mt-2 text-red-500 text italic text-center"></p>
    </div>
    
    <div>
      <div class="text-xl">หมายเหตุ</div>
      <textarea id="note" class=" mt-4 textarea textarea-bordered note w-full" rows="3" placeholder="Note"></textarea>
      <p class="mt-2 text-red-500 text italic"></p>
    </div>
  
  `;

  new ModalAlert({ 
    title: 'เพิ่มรายการเมนู',
    body: form,
    confirmBtnText: 'เพิ่มรายการ',
    onConfirm: () => addOrderList(index)
  }).show();
}

function addOrderList(index) {

  const optionVal = $('input[name="option"]:checked').val();
  const quantity = Number($('#quantity').val());
  const note = $('#note').val();
  let status = true;

  setWarning($('#quantity').parent(), '');
  setWarning('#note', '');
  
  if (quantity < 1) {
    setWarning($('#quantity').parent(), '** ป้อนจำนวนอย่างน้อย 1 หน่วย')
    status = false;
  }

  if (note.length > 255) {
    setWarning('#note', '** ป้อนตัวอักษรได้ไม่เกิน 255 ตัว');
    status = false;
  }
  
  if (status) {
    const { id, name, options } = menuData[index];
    const { name: option, price } = options[optionVal];
    const loc = orders.findIndex(order => 
      order.id === id && 
      order.option === option &&
      (note === '' ? order.note === '-' : order.note === note)
    );
    
    if (loc < 0) {
      orders.push({
        id: id,
        name: name,
        option: option,
        price: price,
        quantity: quantity,
        note: note ? note : '-'
      });
    } else {
      orders[loc].quantity += quantity;
    }

    genOrderList();
    modalAlert.close();
  }
}

function genOrderList() {
  paymentData.total = 0;
  
  let tbody = orders.map((menu, index) => {
    const { name, option, price, quantity, note } = menu;
    const sumPrice = quantity * price;
    paymentData.total += sumPrice;

    return `
      <tr class="cursor-pointer hover">
        <td>${name}: ${option} ${note != '-' ? `, *${note}`: ''}</td>
        <td>${quantity}</td>
        <td>฿${sumPrice.toString().replace(/\B(?=(\d{3})+(?!\d))/g, ',')}</td>
        <td class="cursor-pointer" onclick="removeOrder(${index})">
          <i class="fa-regular fa-trash-can"></i>
        </td>
      </tr>
    `;
  }).join('');

  paymentData.sum = paymentData.total;
  $('#orderList .btn-primary').html(`<i class="fa-solid fa-cash-register"></i> ชำระเงิน: ฿${paymentData.total.toString().replace(/\B(?=(\d{3})+(?!\d))/g, ',')}`);
  $('#orderTable tbody').html(tbody);
}

function removeOrder(index) {
  orders.splice(index, 1);
  genOrderList();
}

// Todo: สมาชิก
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

function checkMember() {
  if (orders.length < 1) return;

  const body = `
    <label for="member" class="text-xl text-blue-500">เป็นสมาชิกไหม</label>
    <div class="my-4 grid grid-cols-2 gap-2">
      <label class="flex items-center gap-2 cursor-pointer"">
        <input 
          type="radio" 
          name="member" 
          class="radio" 
          checked="checked" 
          value="true" 
          onchange="$('#tel').parent().toggleClass('hidden');"
        /> เป็น
      </label>

      <label class="flex items-center gap-2 cursor-pointer"">
        <input 
          type="radio" 
          name="member" 
          class="radio" 
          value="false"
          onchange="$('#tel').parent().toggleClass('hidden');"
        /> ไม่เป็น
      </label>
    </div>

    <div>
      <label for="tel" class="text-xl text-blue-500">เบอร์โทร</label>
      <input 
        type="text" 
        class="mt-2 input input-bordered w-full" 
        id="tel" 
        placeholder="เบอร์โทร" 
        oninput="this.value = formatTel(this.value)"
      />
      <p class="mt-2 text-red-500 text italic"></p>
    </div>
  `;

  new ModalAlert({ 
    title: 'ชำระเงิน',
    body: body,
    confirmBtnText: 'ต่อไป',
    onConfirm: () => {
      const isMember = $('input[name="member"]:checked').val();
      
      (isMember === 'false') ? payment() : searchMember();
    },
  }).show();
}

function searchMember() {
  const tel = $('#tel').val().split('-').join('');

  setWarning('#tel', '');
  
  if (tel.length < 10) {
    setWarning('#tel', `** ป้อนเบอร์โทรอีก ${10 - tel.length} หลัก`);
    return;
  } else if (!/^0[689]/.test(tel)) {
    setWarning('#tel', '** รูปแบบเบอร์โทรไม่ถูกต้อง');
    return;
  }

  fetch('./memberService', { 
    method: 'POST', 
    body: new URLSearchParams({
      func: 'getMemWithTel',
      tel: tel,
    }) 
  })
  .then((response) => response.json())
  .then((response) => {
    
    const { status, id, message, name, surname, point } = response;
    const total = paymentData.total;
    
    if (status !== 'success') {
      throw new Error(message);
    }
  
    const body = `
      <div class="text-lg text-blue-300">ข้อมูลสมาชิก</div>
      <div class="my-4 ml-2">
        <div class="my-2 flex items-center gap-4">
          <div class="text-lg w-24">ชื่อสมาชิก:</div>
          <div class="text-lg">คุณ${name} ${surname}</div>
        </div>

        <div class="my-2 flex items-center gap-4">
          <div class="text-lg w-24">คะแนนสะสม:</div>
          <div class="text-lg">${point}</div>
        </div>
      </div>

      <div class="mt-2">
        <div>
          <div class="text-lg text-blue-300">ใช้คะแนนเป็นส่วนลด</div>
          <div class="pl-1 text-blue-100">ใช้คะแนนได้ไม่เกิน ${(point/100 < total ? point : total * 100)}</div>
        </div>
        <input 
          type="text" 
          class="mt-2 input input-bordered w-full" 
          id="point" 
          placeholder="จำนวนคะแนน"
          oninput="this.value = this.value.replace(/[^0-9]/g, '')"
          maxlength="6"
        />
        <p class="mt-2 text-red-500 text italic"></p>
      </div>
    `;
    
    new ModalAlert({ 
      title: 'ชำระเงิน',
      body: body,
      confirmBtnText: 'ต่อไป',
      onConfirm: () => {
        const usePoint = Number($('#point').val());
        const discount = usePoint / 100;
        const total = paymentData.total
        
        setWarning('#point', '');
        
        if (usePoint > point) {
          setWarning('#point', '** มีคะแนนไม่พอ');
          return;
        } else if (discount > total) {
          setWarning('#point', `** ใช้คะแนนได้ไม่เกิน ${total * 100}`);
          return;
        } else if (!Number.isInteger(usePoint / 100)) {
          setWarning('#point', '** ป้อนคะแนนในรูปแบบที่หารร้อยลงตัวเท่านั้น');
          return;
        }

        paymentData.memberId = id;
        paymentData.usePoint = usePoint;
        paymentData.discount = discount;
        paymentData.sum = total - discount; 
        payment();
      },
    }).show();
  })
  .catch((error) => {
    console.error(error);
    
    new ModalAlert({ 
      title: 'ค้นหาข้อมูลสมาชิกไม่สำเร็จ',
      text: error.message,
      errorColor: true
    }).show();
  });

}

// Todo: ชำระเงิน
function payment() {
  const { total, discount, sum } = paymentData;
  const body = `
    <div class="flex flex-col gap-4">
      <div class="flex items-center gap-4">
        <div class="text-lg w-28">ราคาสินค้า:</div>
        <div class="text-lg">฿${total}</div>
      </div>

      <div class="flex items-center gap-4">
        <div class="text-lg w-28">ส่วนลด:</div>
        <div class="text-lg">฿${discount}</div>
      </div>

      <div class="flex items-center gap-4">
        <div class="text-lg text-amber-500 w-28">ราคารวม:</div>
        <div class="text-2xl text-amber-500">฿${sum}</div>
      </div>
      
      <div class="flex items-center gap-4 text-red-500" id="change">
        <div class="text-lg w-28">เงินทอน:</div>
        <div class="text-xl">฿-${sum}</div>
      </div>
    </div>

    <div class="divider"></div>

    <div>
      <div class="text-xl text-blue-400">ช่องทางการชำระเงิน</div>
      
      <div class="my-4 grid grid-cols-2 gap-2">
        <label class="flex items-center gap-2 cursor-pointer" onclick="toggleCashInput()">
          <input type="radio" name="payment" class="radio" checked="checked" value="cash"> เงินสด
        </label>

        <label class="flex items-center gap-2 cursor-pointer" onclick="toggleCashInput()">
          <input type="radio" name="payment" class="radio" value="e-payment"> สแกน / โอน จ่าย
        </label>
      </div>
    </div>

    <div>
      <div class="text-xl text-blue-400">เงินที่รับมา</div>
      <input 
        type="text" 
        class="mt-2 input input-bordered w-full" 
        id="cash" 
        placeholder="เงินที่รับมา" 
        maxlength="6" 
        oninput="calChange(this)"
      />
      <p class="mt-2 text-red-500 text italic"></p>
    </div>
  `;

  new ModalAlert({ 
    title: 'ชำระเงิน',
    body: body,
    confirmBtnText: 'ยืนยัน',
    onConfirm: () => createOrder(),
  }).show();
}

function toggleCashInput() {
  const method = $('input[name="payment"]:checked').val();

  if (method === 'cash') {
    $('#cash').parent().show();
    $('#change').show();
  } else {
    $('#cash').parent().hide();
    $('#change').hide();
  }
}

function calChange(element) {
  element.value = element.value.replace(/[^0-9]/g, '');

  const change = Number(element.value) - paymentData.sum;
  
  $('#change').children().eq(1).html(`฿${change}`);

  if (change > 0) {
    $('#change').removeClass('text-red-500').addClass('text-green-500');
  } else {
    $('#change').removeClass('text-green-500').addClass('text-red-500');
  }
}

// Todo: บันทึก Order
function createOrder() {
  const method = $('input[name="payment"]:checked').val();
  const cash = $('#cash').val();

  setWarning('#cash', '');

  if (method === 'cash' && cash < paymentData.total) {
    setWarning('#cash', '** รับเงินมาไม่ครบ');
    return;
  } 

  LoadingModal.fire('กำลังบันทึกออเดอร์');
  
  fetch('./orderService', { 
    method: 'POST', 
    body: new URLSearchParams({
      func: 'createOrder',
      paymentData: JSON.stringify(paymentData),
      orders: JSON.stringify(orders),
    }) 
  })
  .then((response) => response.json())
  .then((response) => {
    
    const { status, orderNumber } = response;
    
    if (status !== 'success') {
      throw new Error(response.message);
    }
    
    paymentData = {
      total: 0,
      memberId: '-',
      usePoint: 0,
      discount: 0,
      sum: 0
    }
    orders = [];
    genOrderList();

    new ModalAlert({ 
      title: 'บันทึกออเดอร์แล้ว',
      text: `หมายเลขออเดอร์คือ ${orderNumber}`,
    }).show();
      
  })
  .catch((error) => {
    console.error(error);
    
    new ModalAlert({ 
      title: 'บันทึกออเดอร์ไม่สำเร็จ',
      text: error.message,
      errorColor: true
    }).show();
  });
}
