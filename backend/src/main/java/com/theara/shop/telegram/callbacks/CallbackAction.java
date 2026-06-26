package com.theara.shop.telegram.callbacks;

/**
 * Inline-button actions. Telegram caps callback_data at 64 bytes, so we use these
 * short codes plus a few numeric args (see {@link CallbackData}) instead of JSON.
 */
public enum CallbackAction {
    HOME,      // show category menu
    CAT,       // CAT:<categoryId>:<page>  -> product list page
    PROD,      // PROD:<productId>         -> product detail
    ADD,       // ADD:<productId>          -> add one to cart
    CART,      // show cart
    INC,       // INC:<productId>          -> quantity +1
    DEC,       // DEC:<productId>          -> quantity -1
    REM,       // REM:<productId>          -> remove line
    CLEAR,     // empty the cart
    CHECKOUT,  // begin checkout flow
    CONFIRM,   // confirm and place order
    CANCEL,    // cancel checkout
    NOOP       // inert button (e.g. page indicator)
}
