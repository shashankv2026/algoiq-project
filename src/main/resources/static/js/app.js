let canTrade = false, timer;
const last = {};
const cls = v => v > 0 ? "up" : v < 0 ? "down" : "";
const cell = (text, c) => $("<td>").text(text).addClass(c || "");
const rupee = v => "₹" + Number(v).toLocaleString("en-IN", {minimumFractionDigits: 2, maximumFractionDigits: 2});
const btn = (text, c, key) => $("<button>").text(text).addClass(c).attr("data-key", key);

function showMessage(text, type) {
    clearTimeout(timer);
    $("#message").attr("class", type).text(text);
    timer = setTimeout(() => $("#message").attr("class", ""), 5000);
}
const fail = x => showMessage(x.responseJSON?.message || x.responseJSON?.messages?.join(". ")
    || "Request failed. Reload the page and sign in again.", "error");

function rows(id, list, cols, empty) {
    $(id).empty().append(list.length ? list : $("<tr>").append($("<td>").addClass("empty").attr("colspan", cols).text(empty)));
}

function refresh() {
    $.when($.get("/api/instruments"), $.get("/api/watchlist"), $.get("/api/positions"), $.get("/api/orders")).done((i, w, p, o) => {
        const symbols = i[0].map(x => x.symbol).join();
        if ($("#pick").data("symbols") !== symbols) {
            $("#pick, #symbol, #s-remove").empty();
            i[0].forEach(x => {
                $("#pick, #symbol").append(new Option(x.symbol));
                $("#s-remove").append(new Option(x.symbol, x.id));
            });
            $("#pick").data("symbols", symbols);
        }
        rows("#watchlist-body", i[0].filter(x => w[0].includes(x.symbol)).map(x => {
            const move = x.lastPrice - (last[x.symbol] ?? x.lastPrice);
            const change = x.openPrice ? (x.lastPrice / x.openPrice - 1) * 100 : 0;
            last[x.symbol] = x.lastPrice;
            const actions = $("<td>");
            if (canTrade) actions.append(btn("Trade", "trade-btn", x.symbol), " ");
            actions.append(btn("Remove", "remove-btn", x.symbol));
            return $("<tr>").append(cell(x.symbol), cell(rupee(x.lastPrice), cls(move)), cell(change.toFixed(2) + "%", cls(change)), actions);
        }), 4, "Your watchlist is empty. Pick a symbol and add it.");

        const pos = p[0].positions;
        $("#funds").text(rupee(p[0].funds));
        ["realised", "mtm"].forEach(k => {
            const total = pos.reduce((t, x) => t + x[k], 0);
            $("#" + k).text(rupee(total)).attr("class", cls(total));
        });
        rows("#history-body", p[0].sales.map(x => $("<tr>").append(cell(x.time.replace("T", " ").slice(0, 19)), cell(x.symbol),
            cell(x.quantity), cell(rupee(x.buy)), cell(rupee(x.sell)), cell(rupee(x.profit), cls(x.profit)))), 6, "No sales yet.");
        rows("#positions-body", pos.filter(x => x.quantity > 0).map(x => $("<tr>").append(cell(x.symbol), cell(x.quantity), cell(rupee(x.average)),
            cell(rupee(x.price)), cell(rupee(x.realised), cls(x.realised)), cell(rupee(x.mtm), cls(x.mtm)),
            $("<td>").append(canTrade && x.quantity > 0 ? btn("Sell", "sell-btn", x.symbol).data("qty", x.quantity) : ""))), 7, "No positions yet.");

        rows("#orders-body", o[0].map(x => {
            const action = cell(x.reason || "");
            if (canTrade && x.status === "Open") action.append(btn("Cancel", "cancel-btn", x.id));
            return $("<tr>").append(cell(x.createdAt.replace("T", " ").slice(0, 19)), cell(x.symbol),
                cell(x.side, x.side === "BUY" ? "up" : "down"), cell(x.orderType), cell(x.quantity),
                cell(rupee(x.price)), cell(x.status), action);
        }), 8, "No orders yet.");
    });
}

function send(url, method) { return $.ajax({url: url, method: method}).done(refresh).fail(fail); }
$("#add").on("click", () => send("/api/watchlist/" + $("#pick").val(), "POST"));
$(document).on("click", ".remove-btn", function() { send("/api/watchlist/" + $(this).data("key"), "DELETE"); });
$(document).on("click", ".cancel-btn", function() {
    send("/api/orders/" + $(this).data("key"), "DELETE").done(() => showMessage("Order cancelled", "success"));
});
$(document).on("click", ".trade-btn", function() { $("#symbol").val($(this).data("key")); $("#quantity").focus(); });

$(document).on("click", ".sell-btn", function() {
    $("input[name=side][value=SELL]").prop("checked", true).trigger("change");
    $("#symbol").val($(this).data("key"));
    $("#quantity").val($(this).data("qty")).focus().select();
    $("#order-form")[0].scrollIntoView({behavior: "smooth"});
});

const side = () => $("input[name=side]:checked").val();
$("input[name=side]").on("change", () => $("#submit").text(side() === "BUY" ? "Buy" : "Sell").toggleClass("sell", side() === "SELL"));
$("#orderType").on("change", function() { $("#price-field").prop("hidden", this.value !== "LIMIT"); });

$("#order-form").on("submit", function(e) {
    e.preventDefault();
    const type = $("#orderType").val();
    const order = {symbol: $("#symbol").val(), side: side(), orderType: type, quantity: Number($("#quantity").val()),
        price: type === "LIMIT" && $("#price").val() ? Number($("#price").val()) : null};
    const errors = validateOrder(order);
    if (errors.length) return showMessage(errors.join(". "), "error");
    $("#submit").prop("disabled", true);
    $.ajax({url: "/api/orders", method: "POST", contentType: "application/json", data: JSON.stringify(order)})
        .done(x => { showMessage(`Order #${x.id} ${x.status.toLowerCase()}. ${x.reason || ""}`, x.status === "Rejected" ? "error" : "success"); refresh(); })
        .fail(fail)
        .always(() => $("#submit").prop("disabled", false));
});

$("#stock-form").on("submit", function(e) {
    e.preventDefault();
    const stock = {symbol: $("#s-symbol").val().trim().toUpperCase(), name: $("#s-name").val().trim(),
        exchange: $("#s-exchange").val(), lotSize: Number($("#s-lot").val()), lastPrice: Number($("#s-price").val())};
    $.ajax({url: "/api/instruments", method: "POST", contentType: "application/json", data: JSON.stringify(stock)})
        .done(() => { this.reset(); showMessage(stock.symbol + " added", "success"); refresh(); })
        .fail(fail);
});
$("#remove-stock").on("click", () => send("/api/instruments/" + $("#s-remove").val(), "DELETE")
    .done(() => showMessage("Stock removed", "success")));

$.get("/api/me").done(me => {
    $("#admin").prop("hidden", !me.isAdmin);
    canTrade = me.canTrade;
    $("#who").text(me.name);
    $("#csrf").val(me.token);
    $("#order-form").prop("hidden", !canTrade);
    $("#readonly").prop("hidden", canTrade);
    $.ajaxSetup({headers: {[me.header]: me.token}});
    refresh();
    setInterval(refresh, 2000);
});
