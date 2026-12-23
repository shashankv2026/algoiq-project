const trades = [ {symbol:"INFY", side:"BUY", qty:10, price:1500}, {symbol:"TCS", side:"BUY", qty:5, price:3500}, {symbol:"INFY", side:"SELL", qty:10, price:1530}, {symbol:"SBIN", side:"BUY", qty:20, price:800}, {symbol:"TCS", side:"SELL", qty:5, price:3460}, {symbol:"SBIN", side:"SELL", qty:10, price:812}];

const summarise = (trades) => {

    const summary = trades.reduce((acc, trade) => {
        const {symbol, side, qty, price} = trade;
        if (!acc[symbol]) {
            acc[symbol] = {
                symbol: symbol,
                buyQty: 0,
                sellQty: 0,
                openQty: 0,
                avgBuy: 0,
                realised: 0,
                buyValue: 0
            };
        }

        const item = acc[symbol];

        if (side === "BUY") {
            item.buyQty += qty;
            item.buyValue += qty * price;
            item.avgBuy = item.buyValue / item.buyQty;
            item.openQty += qty;
        }

        if (side === "SELL") {
            item.sellQty += qty;
            item.realised += (price - item.avgBuy) * qty;
            item.openQty -= qty;
        }

        return acc;

    }, {});

    return Object.values(summary).map(
        ({symbol, buyQty, sellQty, openQty, avgBuy, realised}) => ({
            symbol,
            buyQty,
            sellQty,
            openQty,
            avgBuy,
            realised
        })
    );
};


const totalRealised = (summary) => {
    return summary.reduce(
        (total, item) => total + item.realised,
        0
    );
};


const validateOrder = ({symbol, orderType, quantity, price}) => {

    const errors = [];

    if (!symbol || !symbol.trim()) {
        errors.push("Symbol is required");
    }

    if (!Number.isInteger(quantity) || quantity < 1) {
        errors.push("Quantity must be a whole number of at least 1");
    }

    if (orderType === "LIMIT") {

        if (typeof price !== "number" ||
            !Number.isFinite(price) ||
            price <= 0) {

			errors.push("Price must be greater than 0 for LIMIT orders");

        } else if (
            Math.abs(price * 20 - Math.round(price * 20)) > 1e-8
        ) {
            errors.push("Price must be a multiple of 0.05 (tick size)");
        }
    }

    return errors;
};


const summary = summarise(trades);

console.log("----- P&L REPORT -----");

summary.forEach(({symbol, openQty, avgBuy, realised}) => {

    console.log(
        `${symbol} | open ${openQty} | avg buy ${avgBuy.toFixed(2)} | realised ${realised.toFixed(2)}`
    );

});

console.log(
    `Total realised P&L: ${totalRealised(summary).toFixed(2)}`
);


console.log("Valid order:");

console.log(
    validateOrder({
        symbol: "INFY",
        orderType: "LIMIT",
        quantity: 10,
        price: 1500.05
    })
);


console.log("Invalid order:");

console.log(
    validateOrder({
        symbol: "",
        orderType: "LIMIT",
        quantity: 0,
        price: 1500.03
    })
);
