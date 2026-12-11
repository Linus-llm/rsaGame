const stages = document.querySelectorAll("[data-stage]");
const steps = document.querySelectorAll("#levels li");
const feedback = document.querySelector("#feedback");
const restartButtons = document.querySelectorAll("[data-restart]");
const primesForm = document.querySelector("#primes-form");
const loadCipherButton = document.querySelector("#load-cipher");
const decryptButton = document.querySelector("#decrypt");
let ciphertext = [];
let busy = false;

function showFeedback(message) {
    feedback.textContent = message;
}

function showResults(values) {
    for (const [name, value] of Object.entries(values)) {
        document.querySelector(`[data-result="${name}"]`).textContent = value;
    }
}

function showStage(level) {
    const completed = level - 1;
    document.querySelector("#level-label").textContent = level === 6 ? "Spillet gennemført" : `Niveau ${level}`;
    document.querySelector("#progress-count").textContent = `${completed} af 5 gennemført`;
    document.querySelector("#progress-bar").value = completed;
    showFeedback("");

    steps.forEach((step, index) => {
        const done = index < completed;
        const active = index === completed;
        step.classList.toggle("completed", done);
        if (active) {
            step.setAttribute("aria-current", "step");
        } else {
            step.removeAttribute("aria-current");
        }
        step.querySelector(".level-state").textContent = done ? "Gennemført" : active ? "I gang" : "Låst";
    });

    stages.forEach(stage => {
        stage.hidden = Number(stage.dataset.stage) !== level;
    });
    document.querySelector(`[data-stage="${level}"] h2`).focus();
}

async function post(path, body) {
    const request = { method: "POST" };
    if (body !== undefined) {
        request.headers = { "Content-Type": "application/json" };
        request.body = JSON.stringify(body);
    }

    let response;
    try {
        response = await fetch(path, request);
    } catch {
        throw new Error("Der er ingen forbindelse til spillet. Tjek, at Java-serveren kører, og prøv igen.");
    }
    if (!response.ok) {
        throw new Error("Serveren kunne ikke behandle dit svar. Tjek dine værdier, og prøv igen.");
    }
    return response.text();
}

async function run(button, action) {
    if (busy) {
        return;
    }
    busy = true;
    button.disabled = true;
    restartButtons.forEach(restart => { restart.disabled = true; });
    showFeedback("");
    try {
        await action();
    } catch (error) {
        showFeedback(error.message);
    } finally {
        busy = false;
        button.disabled = false;
        restartButtons.forEach(restart => { restart.disabled = false; });
    }
}

function bindForm(form, action) {
    form.addEventListener("submit", event => {
        event.preventDefault();
        run(form.querySelector('button[type="submit"]'), () => action(form));
    });
}

function integer(form, name) {
    const value = form.elements.namedItem(name).valueAsNumber;
    if (!Number.isSafeInteger(value)) {
        throw new Error(`Indtast et gyldigt heltal for ${name}.`);
    }
    return value;
}

function selectedPrimes() {
    return new FormData(primesForm).getAll("prime").map(Number);
}

primesForm.addEventListener("change", event => {
    let count = selectedPrimes().length;
    if (count > 2) {
        event.target.checked = false;
        count = 2;
        showFeedback("Fravælg et tal, før du vælger et nyt.");
    } else {
        showFeedback("");
    }
    document.querySelector("#prime-count").textContent = `${count} af 2 valgt`;
});

bindForm(primesForm, async () => {
    const selected = selectedPrimes();
    if (selected.length !== 2) {
        showFeedback("Vælg præcis to tal.");
        return;
    }
    const [p, q] = selected;
    const reply = await post("/game", { p, q });
    if (reply !== "true") {
        showFeedback("Vælg to forskellige primtal. Et primtal kan kun deles med 1 og sig selv.");
        return;
    }
    document.querySelector("#chosen-primes").textContent = `p = ${p}  ·  q = ${q}`;
    showResults({ p, q });
    showStage(2);
});

bindForm(document.querySelector("#public-form"), async form => {
    const n = integer(form, "n");
    const phi = integer(form, "phi");
    const e = integer(form, "e");
    const reply = await post("/game/level2", { n, phi, e });
    if (!reply.startsWith("Public key:")) {
        showFeedback(reply);
        return;
    }
    const publicKey = `(${n}, ${e})`;
    document.querySelector("#public-key").textContent = `(n, e) = ${publicKey}  ·  φ(n) = ${phi}`;
    showResults({ n, phi, e, publicKey });
    showStage(3);
});

bindForm(document.querySelector("#private-form"), async form => {
    const d = integer(form, "d");
    const reply = await post("/game/level3", { d });
    if (!reply.startsWith("private key:")) {
        showFeedback(reply);
        return;
    }
    const privateKey = reply.slice("private key:".length).trim();
    document.querySelector("#private-key").textContent = `Privat nøgle (n, d) = ${privateKey}`;
    showResults({ d, privateKey });
    showStage(4);
    await loadCiphertext();
});

async function loadCiphertext() {
    const reply = await post("/game/level4");
    let values;
    try {
        values = JSON.parse(reply);
    } catch {
        showFeedback(reply);
        return;
    }
    if (!Array.isArray(values)) {
        showFeedback("Spillet kunne ikke hente den krypterede besked.");
        return;
    }
    ciphertext = values;
    document.querySelector("#ciphertext").textContent = `[${ciphertext.join(", ")}]`;
    document.querySelector("#cipher-panel").hidden = false;
    loadCipherButton.hidden = true;
}

loadCipherButton.addEventListener("click", () => run(loadCipherButton, loadCiphertext));
decryptButton.addEventListener("click", () => run(decryptButton, async () => {
    const message = await post("/game/level4/decrypt", { cipher: ciphertext });
    document.querySelector("#decoded").textContent = message;
    document.querySelector("#decoded-panel").hidden = false;
    decryptButton.hidden = true;
    document.querySelector("#continue").focus();
}));

document.querySelector("#continue").addEventListener("click", () => showStage(5));
bindForm(document.querySelector("#victory-form"), async form => {
    const x = form.elements.namedItem("x").value;
    const reply = await post("/game/victory", { x });
    if (!reply.startsWith("Du har gennemført")) {
        showFeedback(reply);
        return;
    }
    showStage(6);
});

restartButtons.forEach(button => {
    button.addEventListener("click", () => window.location.reload());
});
