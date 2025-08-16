// Todo: ตรวจสอบการ Login
fetch('./authService', {
  method: 'POST',
  body: new URLSearchParams({
    func: 'checkAuth',
    roles: 'เจ้าของร้าน'
  })
})
.then((response) => response.json())
.then((response) => {
  
  const { status, name, role, timestamp, data } = response;
  
  if (status !== 'error') {
    
    genNavbar(name, role, timestamp, './', 4);
    selectMonth();

  } else {
    throw new Error(response.message);
  }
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

function selectMonth() {
  new ModalAlert({
    title: 'ยอดขายรายเดือน',
    body: `
      <div>
        <label for="tel" class="text-xl text-blue-500">เดือน/ปี ที่ต้องการดูข้อมูล</label>
        <input 
          type="month" 
          class="mt-2 input input-bordered w-full" 
          id="date" 
        />
        <p class="mt-2 text-red-500 text italic"></p>
      </div>
    `,
    onConfirm: () => {
      const date = $('#date').val();
      const setWarning = (id, text) => $(id).siblings().eq(1).text(text);
      
      setWarning('#date', '');

      if (!date) {
        setWarning('#date', '**กรุณาเลือกเดือน/ปี');
        return;
      }
      
      LoadingModal.fire('กำลังโหลดข้อมูล');
      const [year, month] = date.split('-').map(Number);
      const start = new Date(year, month - 1, 2);
      const end = new Date(year, month, 1);

      fetch('./orderService', { 
        method: 'POST', 
        body: new URLSearchParams({
          func: 'getDashboard',
          startDate: start.toISOString().split('T')[0],
          endDate: end.toISOString().split('T')[0],
        }) 
      })
      .then((response) => response.json())
      .then((response) => {
        
        const { status, message, income, customers } = response;
        const monthName = [
          "มกราคม", "กุมภาพันธ์", "มีนาคม", "เมษายน", "พฤษภาคม", "มิถุนายน", 
          "กรกฎาคม", "สิงหาคม", "กันยายน", "ตุลาคม", "พฤศจิกายน", "ธันวาคม"
        ];

        if (status !== 'success') {
          throw new Error(message);
        }

        const totalIncome = genIncomeChart(income);
        const totalOrder = genCustomerChart(customers);

        $('#totalIncome').html(totalIncome.toString().replace(/\B(?=(\d{3})+(?!\d))/g, ','));
        $('#totalOrder').html(totalOrder.toString().replace(/\B(?=(\d{3})+(?!\d))/g, ','));
        $('#month').html('เดือน' + monthName[month - 1]);
        $('#body').removeClass('hidden');
        modalAlert.close();
      })
      .catch((error) => {
        console.error(error);
        
        new ModalAlert({ 
          title: 'ค้นหาข้อมูลไม่สำเร็จ',
          text: error.message,
          errorColor: true
        }).show();
      });
    }
  
  }).show();
}

function genIncomeChart(data) {
  const labels = [];
  const value = [];
  let total = 0;
  
  data.forEach(({date, income}) => {
    total += Number(income);
    labels.push(date.split('-')[2]);
    value.push(Number(income));
  });
  console.log(total);

  const options = {
    indexAxis: "x",
    responsive: true,
    scales: {
      x: {
        stacked: true,
      },
      y: {
        stacked: true
      }
    },
    plugins: {
      datalabels: {
        formatter: (value) => {
          if (value > 0) {
            return value.toString().replace(/\B(?=(\d{3})+(?!\d))/g, ',');
          } else {
            return "";
          }
        },
        color: "#fff",
        anchor: "center",
        align: "center"
      },
    },
    aspectRatio: 3
  };

  if (screen.width <= 1024) {
    options.aspectRatio = 2;
  }
  if (screen.width <= 425) {
    options.aspectRatio = 1;
  }
  
  $('#daily').html('<canvas></canvas>');

  new Chart($('#daily canvas'), {
    options: options,
    type: 'line',
    plugins: [ChartDataLabels],
    data: {
      labels: labels,
      datasets: [
        {
          label: "บาท",
          data: value,
          fill: false,
          lineTension: 0,
          backgroundColor: "#1C3879",
          borderColor: "#1C3879"
        }
      ]
    },
  });

  return total;
}

function genCustomerChart(data) {
  const labels = [];
  const member = [];
  const nonMember = [];
  let total = 0;

  data.forEach(({date, isMember, notMember}) => {
    total += Number(isMember) + Number(notMember);

    labels.push(date.split('-')[2]);
    member.push(Number(isMember));
    nonMember.push(Number(notMember));
  });

  const opt = {
    indexAxis: "x",
    responsive: true,
    scales: {
      x: {
        stacked: true,
      },
      y: {
        stacked: true
      }
    },
    plugins: {
      datalabels: {
        formatter: (value) => {
          if (value > 0) {
            return value.toString().replace(/\B(?=(\d{3})+(?!\d))/g, ',');
          } else {
            return "";
          }
        },
        color: "#fff",
        anchor: "center",
        align: "center"
      },
    },
    aspectRatio: 3
  };

  if (screen.width <= 1024) {
    opt.aspectRatio = 2;
  }
  if (screen.width <= 425) {
    opt.aspectRatio = 1;
  }
  
  $('#customer').html('<canvas></canvas>');
  new Chart($('#customer canvas'), {
    options: opt,
    type: "bar",
    plugins: [ChartDataLabels],
    data: {
      labels: labels,
      datasets: [
        {
          label: 'สมาชิก',
          fill: false,
          lineTension: 0,
          backgroundColor: '#1C3879',
          borderColor: '#1C3879',
          data: member,
        },
        {
          label: 'ไม่ไช่สมาชิก',
          fill: false,
          lineTension: 0,
          backgroundColor: '#555',
          borderColor: '#555',
          data: nonMember,
        }
      ],
    },
  });

  return total;
}