package com.theara.shop.telegram.keyboards;

import com.theara.shop.config.BotProperties;
import com.theara.shop.dto.response.CartView;
import com.theara.shop.entity.Category;
import com.theara.shop.entity.Product;
import com.theara.shop.telegram.callbacks.CallbackAction;
import com.theara.shop.telegram.callbacks.CallbackData;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;

import java.util.ArrayList;
import java.util.List;

/** Builds the inline keyboards that drive the shop UI. */
@Component
@RequiredArgsConstructor
public class KeyboardFactory {
    private final BotProperties props;

    /** One button per category (two per row) + a cart shortcut. */
    public InlineKeyboardMarkup categories(List<Category> categories, int cartCount) {
        List<List<InlineKeyboardButton>> rows = new ArrayList<>();
        List<InlineKeyboardButton> row = new ArrayList<>();
        for (Category c : categories) {
            String label = (c.getIcon() != null ? c.getIcon() + " " : "") + c.getName();
            row.add(button(label, CallbackData.of(CallbackAction.CAT, c.getId(), 0L)));
            if (row.size() == 2) {
                rows.add(row);
                row = new ArrayList<>();
            }
        }
        if (!row.isEmpty()) rows.add(row);
        rows.add(List.of(button(cartLabel(cartCount), CallbackData.of(CallbackAction.CART))));
        return markup(rows);
    }

    /** Product list page: one product per row + pagination + nav. */
    public InlineKeyboardMarkup productList(Long categoryId, Page<Product> page, int cartCount) {
        List<List<InlineKeyboardButton>> rows = new ArrayList<>();
        for (Product p : page.getContent()) {
            String label = p.getName() + " — " + money(p.getPrice());
            rows.add(List.of(button(label, CallbackData.of(CallbackAction.PROD, p.getId()))));
        }

        List<InlineKeyboardButton> pager = new ArrayList<>();
        int current = page.getNumber();
        if (current > 0) {
            pager.add(button("⬅️", CallbackData.of(CallbackAction.CAT, categoryId, (long) (current - 1))));
        }
        pager.add(button((current + 1) + "/" + Math.max(page.getTotalPages(), 1),
                CallbackData.of(CallbackAction.NOOP)));
        if (current < page.getTotalPages() - 1) {
            pager.add(button("➡️", CallbackData.of(CallbackAction.CAT, categoryId, (long) (current + 1))));
        }
        rows.add(pager);

        rows.add(List.of(
                button("🏠 Categories", CallbackData.of(CallbackAction.HOME)),
                button(cartLabel(cartCount), CallbackData.of(CallbackAction.CART))));
        return markup(rows);
    }

    /** Product detail actions. */
    public InlineKeyboardMarkup productDetail(Product product) {
        List<List<InlineKeyboardButton>> rows = new ArrayList<>();
        rows.add(List.of(button("➕ Add to cart", CallbackData.of(CallbackAction.ADD, product.getId()))));
        rows.add(List.of(
                button("⬅️ Back", CallbackData.of(CallbackAction.CAT, product.getCategory().getId(), 0L)),
                button("🛒 Cart", CallbackData.of(CallbackAction.CART))));
        return markup(rows);
    }

    /** Cart view with per-line quantity controls + checkout. */
    public InlineKeyboardMarkup cart(CartView cart) {
        List<List<InlineKeyboardButton>> rows = new ArrayList<>();
        for (CartView.Line line : cart.lines()) {
            rows.add(List.of(button(trim(line.productName()) + "  ×" + line.quantity(),
                    CallbackData.of(CallbackAction.NOOP))));
            rows.add(List.of(
                    button("➖", CallbackData.of(CallbackAction.DEC, line.productId())),
                    button(money(line.lineTotal()), CallbackData.of(CallbackAction.NOOP)),
                    button("➕", CallbackData.of(CallbackAction.INC, line.productId())),
                    button("🗑", CallbackData.of(CallbackAction.REM, line.productId()))));
        }
        if (!cart.isEmpty()) {
            rows.add(List.of(button("✅ Checkout", CallbackData.of(CallbackAction.CHECKOUT))));
            rows.add(List.of(
                    button("🧹 Clear", CallbackData.of(CallbackAction.CLEAR)),
                    button("🏠 Shop", CallbackData.of(CallbackAction.HOME))));
        } else {
            rows.add(List.of(button("🏠 Browse products", CallbackData.of(CallbackAction.HOME))));
        }
        return markup(rows);
    }

    /** Single cancel button shown while collecting checkout details. */
    public InlineKeyboardMarkup cancelOnly() {
        return markup(List.of(List.of(
                button("❌ Cancel checkout", CallbackData.of(CallbackAction.CANCEL)))));
    }

    /** Confirm / cancel buttons shown on the order summary. */
    public InlineKeyboardMarkup checkoutConfirm() {
        return markup(List.of(List.of(
                button("✅ Confirm order", CallbackData.of(CallbackAction.CONFIRM)),
                button("❌ Cancel", CallbackData.of(CallbackAction.CANCEL)))));
    }

    // ---- helpers ----

    private String cartLabel(int count) {
        return count > 0 ? "🛒 Cart (" + count + ")" : "🛒 Cart";
    }

    private String money(java.math.BigDecimal amount) {
        return props.getCurrency() + amount.stripTrailingZeros().toPlainString();
    }

    private String trim(String name) {
        return name.length() > 28 ? name.substring(0, 27) + "…" : name;
    }

    private InlineKeyboardButton button(String text, CallbackData data) {
        return InlineKeyboardButton.builder().text(text).callbackData(data.encode()).build();
    }

    private InlineKeyboardMarkup markup(List<List<InlineKeyboardButton>> rows) {
        return InlineKeyboardMarkup.builder().keyboard(rows).build();
    }
}
