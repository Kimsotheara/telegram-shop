package com.theara.shop.telegram;

import com.theara.shop.config.BotProperties;
import com.theara.shop.dto.response.CartView;
import com.theara.shop.entity.Category;
import com.theara.shop.entity.Order;
import com.theara.shop.entity.Product;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/** Builds the HTML message bodies. Centralised so handlers stay about flow, not formatting. */
@Component
@RequiredArgsConstructor
public class TextRenderer {
    private final BotProperties props;

    public String welcome(String firstName) {
        String who = firstName != null ? ", " + escape(firstName) : "";
        return "👋 <b>Welcome to " + escape(props.getShopName()) + "</b>" + who + "!\n\n"
                + "Browse a category below, add items to your cart, and check out — all here in chat.";
    }

    public String categories() {
        return "🗂 <b>Categories</b>\nPick one to see what's available:";
    }

    public String emptyCategory() {
        return "This category has no products yet. Please check back soon!";
    }

    public String productList(Category category) {
        return "📦 <b>" + escape(category.getName()) + "</b>\nTap a product for details:";
    }

    public String productDetail(Product p) {
        StringBuilder sb = new StringBuilder();
        sb.append("<b>").append(escape(p.getName())).append("</b>\n");
        if (p.getImageUrl() != null && !p.getImageUrl().isBlank()) {
            sb.append("<a href=\"").append(escape(p.getImageUrl())).append("\">&#8205;</a>");
        }
        if (p.getDescription() != null && !p.getDescription().isBlank()) {
            sb.append("\n").append(escape(p.getDescription()));
        }
        sb.append("\n\n💵 Price: <b>").append(money(p.getPrice())).append("</b>");
        sb.append("\n📦 In stock: ").append(p.getStockQty());
        return sb.toString();
    }

    public String cart(CartView cart) {
        if (cart.isEmpty()) {
            return "🛒 <b>Your cart is empty</b>\nBrowse the shop and add something tasty!";
        }
        StringBuilder sb = new StringBuilder("🛒 <b>Your cart</b>\n\n");
        for (CartView.Line line : cart.lines()) {
            sb.append("• ").append(escape(line.productName()))
                    .append("  ×").append(line.quantity())
                    .append("  = ").append(money(line.lineTotal())).append("\n");
        }
        sb.append("\n<b>Total: ").append(money(cart.total())).append("</b>");
        return sb.toString();
    }

    public String askAddress() {
        return "🚚 <b>Checkout</b>\n\nPlease type your <b>delivery address</b>:";
    }

    public String askPhone() {
        return "📞 Now type your <b>phone number</b> so we can reach you:";
    }

    public String orderSummary(CartView cart, String address, String phone) {
        return cart(cart)
                + "\n\n🚚 Deliver to: " + escape(address)
                + "\n📞 Phone: " + escape(phone)
                + "\n\nConfirm your order?";
    }

    public String orderConfirmation(Order order) {
        return "✅ <b>Order #" + order.getId() + " placed!</b>\n\n"
                + "Total: <b>" + money(order.getTotalAmount()) + "</b>\n"
                + "Status: " + order.getStatus() + "\n\n"
                + "We'll contact you shortly to arrange delivery. Thank you! 🙏";
    }

    public String checkoutCancelled() {
        return "❌ Checkout cancelled. Your cart is still saved.";
    }

    private String money(BigDecimal amount) {
        return props.getCurrency() + amount.stripTrailingZeros().toPlainString();
    }

    /** Minimal HTML escaping for Telegram's HTML parse mode. */
    private String escape(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
