const shop = document.querySelector("#shop");
const products = document.querySelector("#products");
const cartLines = document.querySelector("#cart-lines");
const emptyCart = document.querySelector("#empty-cart");
const message = document.querySelector("#message");
const buy = document.querySelector("#place-order");
const cart = new Map();
const format = new Intl.NumberFormat("en-IN", {
    style: "currency", currency: "INR", maximumFractionDigits: 0
});
let submitting = false;

async function api(path, options) {
    const response = await fetch(`/api/${path}`, options);
    if (!response.ok) {
        const problem = await response.json().catch(() => ({}));
        throw new Error(problem.detail || "The shop is temporarily unavailable. Please try again.");
    }
    return response.json();
}

function showMessage(text) {
    message.textContent = text;
    message.hidden = !text;
}

function renderCart() {
    cartLines.replaceChildren();
    let total = 0;
    for (const { product, quantity } of cart.values()) {
        const line = document.createElement("li");
        const label = document.createElement("span");
        const subtotal = product.price * quantity;
        total += subtotal;
        label.textContent = `${product.name} · ${quantity} kg · ${format.format(subtotal)}`;
        const remove = document.createElement("button");
        remove.type = "button";
        remove.className = "remove-item";
        remove.textContent = "Remove";
        remove.setAttribute("aria-label", `Remove ${product.name}`);
        remove.disabled = submitting;
        remove.addEventListener("click", () => {
            cart.delete(product.id);
            showMessage(`${product.name} removed from your cart.`);
            renderCart();
        });
        line.append(label, remove);
        cartLines.append(line);
    }
    document.querySelector("#basket-total").value = format.format(total);
    emptyCart.hidden = cart.size > 0;
    buy.disabled = submitting || cart.size === 0;
    for (const button of products.querySelectorAll(".add-to-cart")) {
        button.disabled = submitting;
    }
}

function addProduct(product) {
    const card = document.querySelector("#product-card").content.cloneNode(true);
    const icon = card.querySelector(".product-icon");
    icon.textContent = product.icon;
    icon.classList.add(product.color);
    card.querySelector("h2").textContent = product.name;
    card.querySelector(".price").textContent = `${format.format(product.price)} / kg`;
    card.querySelector("label").htmlFor = product.id;
    const input = card.querySelector("input");
    input.id = product.id;
    const button = card.querySelector("button");
    button.setAttribute("aria-label", `Add ${product.name} to cart`);
    button.addEventListener("click", () => {
        if (submitting || !input.reportValidity()) return;
        const quantity = (cart.get(product.id)?.quantity ?? 0) + input.valueAsNumber;
        if (quantity > Number(input.max)) {
            showMessage(`You can buy up to ${input.max} kg of ${product.name} per order.`);
            return;
        }
        cart.set(product.id, { product, quantity });
        showMessage(`${product.name} added to your cart.`);
        renderCart();
    });
    products.append(card);
}

function showOrder(order) {
    document.querySelector("#order-id").textContent = order.id;
    document.querySelector("#order-total").textContent = format.format(order.total);
    const lines = document.querySelector("#order-lines");
    for (const line of order.lines) {
        const row = lines.insertRow();
        const name = document.createElement("th");
        name.scope = "row";
        name.textContent = line.name;
        row.append(name);
        row.insertCell().textContent = `${line.quantity} kg`;
        row.insertCell().textContent = format.format(line.subtotal);
    }
    shop.hidden = true;
    document.querySelector(".heading").hidden = true;
    document.querySelector("#receipt").hidden = false;
    document.querySelector("#receipt-title").focus();
}

buy.addEventListener("click", async () => {
    if (submitting || cart.size === 0) return;
    const quantities = Object.fromEntries([...cart].map(([id, item]) => [id, item.quantity]));
    submitting = true;
    renderCart();
    showMessage("Saving your order…");
    try {
        const order = await api("orders", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ quantities })
        });
        cart.clear();
        showMessage("");
        showOrder(order);
    } catch (error) {
        showMessage(error.message);
    } finally {
        submitting = false;
        renderCart();
    }
});

api("products").then(catalog => {
    catalog.forEach(addProduct);
    showMessage("");
    shop.hidden = false;
    renderCart();
}).catch(error => showMessage(error.message));
