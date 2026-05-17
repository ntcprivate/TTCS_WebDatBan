const CHATBOT_HISTORY_KEY = "webdatban_chatbot_history";

function saveChatbotHistory() {
    const messages = document.getElementById("chatbotMessages");

    if (messages) {
        sessionStorage.setItem(CHATBOT_HISTORY_KEY, messages.innerHTML);
    }
}

function loadChatbotHistory() {
    const messages = document.getElementById("chatbotMessages");
    const savedHistory = sessionStorage.getItem(CHATBOT_HISTORY_KEY);

    if (messages && savedHistory) {
        messages.innerHTML = savedHistory;
        messages.scrollTop = messages.scrollHeight;
    }
}

function clearChatbotHistoryOnLogout() {
    const logoutLinks = document.querySelectorAll('a[href="/logout"]');

    logoutLinks.forEach(link => {
        link.addEventListener("click", function () {
            sessionStorage.removeItem(CHATBOT_HISTORY_KEY);
        });
    });
}

async function sendChatbotMessage() {
    const input = document.getElementById("chatbotInput");
    const messages = document.getElementById("chatbotMessages");
    const text = input.value.trim();

    if (!text) return;

    messages.innerHTML += `
        <div class="user-msg">
            ${text}
        </div>
    `;

    saveChatbotHistory();

    input.value = "";

    try {
        const response = await fetch("/api/chatbot", {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify({ message: text })
        });

        const data = await response.json();

        messages.innerHTML += `
            <div class="bot-msg">
                ${data.reply}
            </div>
        `;

    } catch (e) {
        messages.innerHTML += `
            <div class="bot-msg">
                Có lỗi xảy ra. Bạn vui lòng thử lại.
            </div>
        `;
    }

    messages.scrollTop = messages.scrollHeight;
    saveChatbotHistory();
}

document.addEventListener("DOMContentLoaded", function () {
    loadChatbotHistory();
    clearChatbotHistoryOnLogout();

    const input = document.getElementById("chatbotInput");

    if (input) {
        input.addEventListener("keydown", function (e) {
            if (e.key === "Enter") {
                sendChatbotMessage();
            }
        });
    }

    const chatbotBox = document.querySelector(".chatbot-box");
    const chatbotToggle = document.getElementById("chatbotToggle");

    if (chatbotBox && chatbotToggle) {
        chatbotToggle.addEventListener("click", function () {
            chatbotBox.classList.toggle("chatbot-minimized");

            chatbotToggle.textContent = chatbotBox.classList.contains("chatbot-minimized")
                ? "+"
                : "−";
        });
    }
});