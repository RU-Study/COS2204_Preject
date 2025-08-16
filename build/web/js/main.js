// Todo: Modal Alert
class ModalAlert {
  constructor(setting) {

    const {
      title,
      text,
      body,

      confirmButton,
      confirmBtnText,
      confirmBtnType,
      onConfirm,

      cancelButton,
      cancelBtnText,
      cancelBtnType,
      onCancel,

      closeButton,
      isLoading,
      isMobileCenter,
      errorColor
    } = setting;

    this.title = title;
    this.text = text;
    this.body = body;

    this.confirmButton = confirmButton;
    this.confirmBtnText = confirmBtnText;
    this.confirmBtnType = confirmBtnType;
    
    if (onConfirm) {
      this.onConfirm = onConfirm;
    } else {
      this.onConfirm = () => this.close();
    }

    this.cancelButton = cancelButton;
    this.cancelBtnText = cancelBtnText;
    this.cancelBtnType = cancelBtnType;
    this.onCancel = onCancel;

    if (onCancel) {
      this.onCancel = onCancel;
    } else {
      this.onCancel = () => this.close();
    }

    this.closeButton = closeButton;
    this.isLoading = isLoading;
    this.isMobileCenter = isMobileCenter;
    this.errorColor = errorColor;
  }

  fire(title) {
    this.title = title;
    this.show();
  }
  
  show() {
    const {
      title,
      text,
      body,

      confirmButton,
      confirmBtnText,
      confirmBtnType,

      cancelButton,
      cancelBtnText,
      cancelBtnType,

      closeButton,
      isLoading,
      isMobileCenter,
      errorColor
    } = this;

    const html = `
      <dialog id="modalAlert" class="modal ${isMobileCenter ? '' : 'modal-bottom sm:modal-middle'}">
        <div class="modal-box">
          <form method="dialog" ${closeButton === false ? 'hidden' : ''}>
            <button class="btn btn-sm btn-circle btn-ghost absolute right-2 top-2">✕</button>
          </form>

          <h3 class="text-xl font-bold text-${errorColor ? 'red' : 'blue'}-500">${title}</h3>

          <div class="modal-body p-4">
            ${text ?  `<span class="text-lg">${text}</span>` : body ? body : ''}
            <span class="loading loading-dots loading-xs mt-2.5 ml-1" ${isLoading ? '' : 'hidden'}></span>
          </div>
          
          <div class="modal-action" ${isLoading ? 'hidden' : ''}>
            <form method="dialog" class="flex gap-4">
              <div 
                id="modalConfirm"
                class="btn btn-md btn-${confirmBtnType ? confirmBtnType : 'primary'}" 
                ${confirmButton === false ? 'hidden' : ''}
              >${confirmBtnText ? confirmBtnText : 'ตกลง'}</div>
              
              <button 
                id="modalCancel"
                class="btn btn-md btn-${cancelBtnType ? cancelBtnType : 'error' }" 
                ${cancelButton ? '' : 'hidden'}
              >${cancelBtnText ? cancelBtnText : 'ปิด'}</button>
            </form>
          </div>
        </div>
        
      </dialog>
    `;

    $('#modalAlert').remove();
    $('body').append(html);
    modalAlert.showModal();

    if (this.onConfirm && typeof this.onConfirm === 'function') {
      
      $('#modalConfirm').off('click').on('click', (event) => {
        event.preventDefault();
        this.onConfirm();
      });
    }

    if (this.onCancel && typeof this.onCancel === 'function') {
      $('#modalCancel').off('click').on('click', (event) => {
        event.preventDefault();
        this.onCancel();
      });
    }
  }

  close() {
    $('#modalAlert').hide();
    $('#modalAlert').remove();
  }
}

const LoadingModal = new ModalAlert({
  text: 'กรุณารอสักครู่',
  isLoading: true,
  closeButton: false,
  isMobileCenter: true
});

// Todo: Navigation Bar
const rolesDb = ['พนักงาน', 'ผู้จัดการ', 'เจ้าของร้าน'];
const navData = [
  {
    type: 0,
    name: "ขายสินค้า",
    link: "",
    role: 0
  },
  {
    type: 1,
    name: "เมนู",
    link: "menu/",
    role: 2,
    child: [
      {
        name: "รายการเมนู",
        link: ""
      },
      {
        name: "เพิ่มเมนู",
        link: "form.html"
      }
    ]
  },
  {
    type: 1,
    name: "สมาชิก",
    link: "member/",
    role: 0,
    child: [
      {
        name: "รายชื่อ",
        link: ""
      },
      {
        name: "สมัครสมาชิก",
        link: "form.html"
      }
    ]
  },
  {
    type: 1,
    name: "พนักงาน",
    link: "employees/",
    role: 1,
    child: [
      {
        name: "รายชื่อพนักงาน",
        link: ""
      },
      {
        name: "เพิ่มรายชื่อ",
        link: "form.html"
      }
    ]
  },
  {
    type: 0,
    name: "ยอดขาย",
    link: "dashboard.html",
    role: 2
  }
];

let startDate = null;

function genNavbar(username, role, timestamp, link, parentPos, childPos) {

  let menuMd = ``, menuSm = ``;

  navData.forEach((parent, parentIndex) => {
    
    for (let i = parent.role; i < rolesDb.length; i++) {
      if (role === rolesDb[i]) {
        if (parent.type === 0 && parentPos === parentIndex) {
          let element = `<li><a class="text-blue-300">${parent.name}</a></li>`;
          
          menuMd += element;
          menuSm += element;
    
        } else if (parent.type === 0) {
          let element = `<li><a href="${link + parent.link}">${parent.name}</a></li>`;
    
          menuMd += element;
          menuSm += element;
        
        } else {
    
          menuMd += `<li> <details>`;
          menuSm += `<li>`;
    
          if (parentPos === parentIndex) {
    
            menuMd += `<summary class="text-blue-300">${parent.name}</summary>`;
            menuSm += `<a class="text-blue-300">${parent.name}</a>`;
    
          } else {
    
            menuMd += `<summary>${parent.name}</summary>`;
            menuSm += `<a>${parent.name}</a>`;
    
          }
    
          menuMd += `<ul class="bg-base-300 w-44 rounded-t-none p-2 z-40">`;
          menuSm += `<ul class="p-2">`;
    
          parent.child.forEach((child, childIndex) => {
    
            if (parentPos === parentIndex && childPos === childIndex) {
              
              let element = `<li><a class="text-blue-300">${child.name}</a></li>`;
              
              menuMd += element;
              menuSm += element;
    
            } else {
    
              let element = `<li><a href="${link + parent.link + child.link}">${child.name}</a></li>`;
    
              menuMd += element;
              menuSm += element;
            }
    
          });
    
          menuMd += `</ul>`;
          menuSm += `</ul>`;
    
          menuMd += `</details> </li>`;
          menuSm += `</li>`;
        }
      }
    }
  });

  let html = `
    <div class="navbar bg-base-200 px-4 md:px-8 lg:px-14 z-30">
      
      <div class="dropdown">
        <div tabindex="0" role="button" class="btn btn-ghost lg:hidden">
          <svg
            xmlns="http://www.w3.org/2000/svg"
            class="h-5 w-5"
            style="margin-left: -10px;"
            fill="none"
            viewBox="0 0 24 24"
            stroke="currentColor">
            <path
              stroke-linecap="round"
              stroke-linejoin="round"
              stroke-width="2"
              d="M4 6h16M4 12h8m-8 6h16" />
          </svg>
        </div>
        <ul tabindex="0" class="menu menu-sm dropdown-content bg-base-300 rounded-box z-40 mt-3 w-52 p-2 shadow">
          ${menuSm}
        </ul>
      </div>
      
      <div class="flex-1 text-lg md:text-xl text-blue-400 block text-center lg:text-left">ระบบจัดการร้านค้า</div>
      
      <div class="hidden lg:flex">
        <ul class="menu menu-horizontal px-1">
          ${menuMd}
        </ul>
      </div>
  
      <div class="dropdown dropdown-end">
        <div tabindex="0" role="button" class="btn btn-ghost btn-circle avatar">
          <div class="w-7 rounded-full">
            <img
              alt="Tailwind CSS Navbar component"
              src="${link}img/user.png" />
          </div>
        </div>
        <ul
          tabindex="0"
          class="menu menu-sm dropdown-content bg-base-300 rounded-box z-40 mt-3 w-52 p-2 py-4 shadow">
          <li>
            <a class="flex justify-between align-middle h-10" href="${link}user.html">
              ${username}
              <span class="badge badge-primary">${role}</span>
            </a>
          </li>
          <li><a class="flex h-10 align-middle" id="workingHours">00:00:00</a></li>
          <li><a class="flex h-10 align-middle" onclick="logout('${link}')">Logout</a></li>
        </ul>
      </div>
      
    </div>
  `;

  $('#navbar').html(html);
  startDate = new Date(timestamp);
  genWorkingHours();
}

function genWorkingHours() {
  const now = new Date();
  const elapsed = new Date(now - startDate);

  const hh = String(elapsed.getUTCHours()).padStart(2, '0');
  const mm = String(elapsed.getUTCMinutes()).padStart(2, '0');
  const ss = String(elapsed.getUTCSeconds()).padStart(2, '0');

  $('#workingHours').html(`${hh}:${mm}:${ss}`);
}

setInterval(genWorkingHours, 1000);

// Todo: Logout
function logout(link) {
  const authParam = new URLSearchParams();
  authParam.append('func', 'logout');

  fetch(`${link}authService`, { method: 'POST' })
  .then(response => response.json())
  .then(response => {    
    if (response.status !== 'error') {
      window.location = `${link}login.html`
    } else {
      throw new Error(response.message);
    }
  })
  .catch(err => console.error(err))
}
