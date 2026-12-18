package com.nhom10.splitmate.expense.model;

/** Danh mục chi tiêu mặc định. */
public enum Category {
    FOOD("Ăn uống", "🍜"),
    ACCOMMODATION("Lưu trú", "🏠"),
    TRANSPORT("Di chuyển", "🚗"),
    UTILITIES("Điện nước", "💡"),
    SHOPPING("Mua sắm", "🛒"),
    ENTERTAINMENT("Giải trí", "🎉"),
    OTHER("Khác", "📦");

    private final String label;
    private final String emoji;

    Category(String label, String emoji) {
        this.label = label;
        this.emoji = emoji;
    }

    public String getLabel() { return label; }
    public String getEmoji() { return emoji; }
    public String getDisplayName() { return emoji + " " + label; }

    public static Category fromName(String name) {
        for (Category c : values()) if (c.name().equals(name)) return c;
        return OTHER;
    }
}
