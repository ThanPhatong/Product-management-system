
public class Category {

    private int categoryId;
    private String categoryName;
    private String description;

    // Constructor used by ProductDAO
    public Category(int categoryId, String categoryName) {
        this(categoryId, categoryName, "");
    }

    // Constructor including description
    public Category(int categoryId, String categoryName, String description) {
        this.categoryId = categoryId;
        this.categoryName = categoryName;
        this.description = description;
    }

    public int getCategoryId() {
        return categoryId;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public String getDescription() {
        return description;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    @Override
    public String toString() {
        return categoryName;
    }
}
