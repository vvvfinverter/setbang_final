// 공용 오피스 예약

window.onload = function() { //onload 시작

    // 현재 날짜 가져오기
    var currentDate = new Date();
    var year = currentDate.getFullYear();
    var month = (currentDate.getMonth() + 1).toString().padStart(2, '0');
    var day = currentDate.getDate().toString().padStart(2, '0');
    var minDate = year + '-' + month + '-' + day;

    // 예약일자 달력의 최소 날짜(min attribute) 설정
    var bookDateInput = document.querySelector('#bookDate');
    bookDateInput.setAttribute('min', minDate);

// submit버튼 클릭시 값들을 가지고 insert함
document.querySelector('#btnSubmit').addEventListener('click', function(){

    var bookDate = document.querySelector('#bookDate').value;
    var bookStartRadio = document.querySelector('input[name="bookStart"]:checked');
    var comboUnits = document.querySelector('#comboUnits').value;
    var book_people = document.querySelector('#book_people').value;

    // 예약일자, 인원, 사용시간, 임대호실이 입력되었는지 체크
    if (bookDate === "") {
        alert("예약일자를 선택하세요.");
        return;
    }

    if (book_people === "") {
        alert("인원을 선택하세요.");
        return;
    }

    if (comboUnits === "") {
        alert("임대호실을 선택하세요.");
        return;
    }

    if (bookStartRadio === null) {
        alert("사용 시간을 선택하세요.");
        return;
    }

    if(!confirm("정말로 예약 하시겠어요?")) return false;

    //컨트롤러로 전송
    frm.action = 'insertpubOfficeBooking.do';
    frm.method = 'POST';
    frm.submit();
});

} // onload 종료


// 라디오 버튼 비활성화 함수
function disableRadioButtons() {
    var radioButtons = document.querySelectorAll('input[name="bookStart"]');
    for (var i = 0; i < radioButtons.length; i++) {
        radioButtons[i].disabled = true;
    }
}

//라디오 버튼 활성화 함수
function enableRadioButtons() {
    var radioButtons = document.querySelectorAll('input[name="bookStart"]');
    for (var i = 0; i < radioButtons.length; i++) {
        radioButtons[i].disabled = false;
    }
}

//라디오 상자와 버튼의 값을 연결하는 하는 함수
function connectButtonToRadio(button) {
    var buttonValue = button.value;
    var radioButtons = document.querySelectorAll('input[name="bookStart"]');
    for (var i = 0; i < radioButtons.length; i++) {
        if (radioButtons[i].value === buttonValue) {
            radioButtons[i].checked = true;
        } else {
            radioButtons[i].checked = false;
        }
    }
}

// 서버에서 예약된 시간 슬롯 목록을 받아 해당 라디오 버튼을 비활성화
function updateBookedSlots(pubCode, bookDate) {
    if (!pubCode || !bookDate) return;

    var xhr = new XMLHttpRequest();
    xhr.open('POST', 'compareTimes.do', true);
    xhr.setRequestHeader('Content-Type', 'application/x-www-form-urlencoded');

    xhr.onreadystatechange = function() {
        if (xhr.readyState === XMLHttpRequest.DONE && xhr.status === 200) {
            var bookedTimes = JSON.parse(xhr.responseText); // ["08:00", "13:00", ...]
            console.log("예약된 시간 슬롯:", bookedTimes);

            var radioButtons = document.getElementsByName("bookStart");
            for (var i = 0; i < radioButtons.length; i++) {
                if (bookedTimes.indexOf(radioButtons[i].value) !== -1) {
                    radioButtons[i].disabled = true;
                    radioButtons[i].checked = false; // 이미 선택된 슬롯이 예약됐을 경우 해제
                } else {
                    radioButtons[i].disabled = false;
                }
            }
        }
    };

    xhr.send('selectValue=' + encodeURIComponent(pubCode) + '&bookDate=' + encodeURIComponent(bookDate));
}

//임대호실 콤보상자 변경 시 예약된 슬롯 재조회
function selectBoxChange() {
    var comboUnitSelect = document.getElementById("comboUnits");
    var hiddenInput = document.getElementById("selectedValue");
    var bookDate = document.getElementById("bookDate").value;

    var selectValue = comboUnitSelect.options[comboUnitSelect.selectedIndex].value;
    console.log("selectValue : " + selectValue);

    hiddenInput.value = comboUnitSelect.value;

    updateBookedSlots(selectValue, bookDate);
}
