document.addEventListener('DOMContentLoaded', () => {
  document.getElementById('start-btn')?.addEventListener('click', startRiddle);
  document.getElementById('submit-btn')?.addEventListener('click', submitAnswer);
  document.getElementById('hint-btn')?.addEventListener('click', getHint);
});

function appendToChat(sender, message) {
  const chatBox = document.getElementById('chat-box');
  const div = document.createElement('div');
  div.classList.add('chat-msg');
  div.classList.add(`from-${sender.toLowerCase()}`);
  div.innerHTML = `<strong>${sender}</strong>${message}<small>${new Date().toLocaleTimeString()}</small>`;
  chatBox.appendChild(div);
  chatBox.scrollTop = chatBox.scrollHeight;
}


async function startRiddle() {
  try {
    const res = await fetch('/api/start', { method: 'POST' });
    const riddle = await res.json();

    // Clear previous chat
    document.getElementById('chat-box').innerHTML = '';
    appendToChat("AI", `🧩 ${riddle.question}`);
  } catch (err) {
    appendToChat("System", "❗ Failed to start riddle. Check backend.");
    console.error(err);
  }
}

async function submitAnswer() {
  const input = document.getElementById('answer-input');
  if (!input) return;

  const userAnswer = input.value.trim();
  if (!userAnswer) {
    appendToChat("System", "❗ Please enter an answer.");
    return;
  }

  appendToChat("You", userAnswer);

  try {
    const res = await fetch('/api/answer', {
      method: 'POST',
      headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
      body: 'userAnswer=' + encodeURIComponent(userAnswer)
    });

    const data = await res.json();

    // Always show userResult unless it's blank (meaning user got it right and round ended)
    if (data.userResult) {
      appendToChat("AI", data.userResult);
    }

    // Only show AI response if it exists (AI guessed after user failed)
    if (data.aiResult) {
      appendToChat("AI", data.aiResult);
    }

    // Update scoreboard
    const [user, ai] = data.score.split('|').map(s => s.split(':')[1].trim());
    document.getElementById('user-score').textContent = user;
    document.getElementById('ai-score').textContent = ai;

    input.value = '';
  } catch (err) {
    appendToChat("System", "❗ Error submitting answer. Did you start the game?");
    console.error(err);
  }
}



async function getHint() {
  try {
    const res = await fetch('/api/hint');
    const hint = await res.text();
    appendToChat("AI", `💡 Hint: ${hint}`);
  } catch (err) {
    appendToChat("System", "❗ Failed to get hint.");
    console.error(err);
  }
}
