import java.util.*;

/** A small in-memory portal for sport equipment and ratings. */
public class Sports {

    private final SortedSet<String> activities = new TreeSet<>();
    private final SortedMap<String, SortedSet<String>> categories = new TreeMap<>();
    private final SortedMap<String, Product> products = new TreeMap<>();

    private static class Product {
        String activity;
        String category;
        List<Rating> ratings = new ArrayList<>();

        Product(String activity, String category) {
            this.activity = activity;
            this.category = category;
        }
    }

    private static class Rating {
        int stars;
        String comment;

        Rating(int stars, String comment) {
            this.stars = stars;
            this.comment = comment;
        }
    }

    public void defineActivities(String... names) throws SportsException {
        if (names == null || names.length == 0) throw new SportsException("No activities provided");
        for (String name : names) activities.add(name);
    }

    public List<String> getActivities() {
        return new ArrayList<>(activities);
    }

    public void addCategory(String name, String... linkedActivities) throws SportsException {
        if (linkedActivities == null) throw new SportsException("No activities provided");
        for (String activity : linkedActivities) {
            if (!activities.contains(activity)) throw new SportsException("Unknown activity: " + activity);
        }
        SortedSet<String> links = categories.get(name);
        if (links == null) {
            links = new TreeSet<>();
            categories.put(name, links);
        }
        links.addAll(Arrays.asList(linkedActivities));
    }

    public int countCategories() {
        return categories.size();
    }

    public List<String> getCategoriesForActivity(String activity) {
        List<String> result = new ArrayList<>();
        for (String category : categories.keySet()) {
            if (categories.get(category).contains(activity)) result.add(category);
        }
        return result;
    }

    public void addProduct(String name, String activityName, String categoryName) throws SportsException {
        if (products.containsKey(name)) throw new SportsException("Product already exists: " + name);
        if (!activities.contains(activityName)) throw new SportsException("Unknown activity: " + activityName);
        if (!categories.containsKey(categoryName) || !categories.get(categoryName).contains(activityName)) {
            throw new SportsException("Category is not linked to activity");
        }
        products.put(name, new Product(activityName, categoryName));
    }

    public List<String> getProductsForCategory(String categoryName) {
        List<String> result = new ArrayList<>();
        for (String name : products.keySet()) {
            if (products.get(name).category.equals(categoryName)) result.add(name);
        }
        return result;
    }

    public List<String> getProductsForActivity(String activityName) {
        List<String> result = new ArrayList<>();
        for (String name : products.keySet()) {
            if (products.get(name).activity.equals(activityName)) result.add(name);
        }
        return result;
    }

    public List<String> getProducts(String activityName, String... categoryNames) {
        List<String> result = new ArrayList<>();
        for (String name : products.keySet()) {
            Product product = products.get(name);
            if (!product.activity.equals(activityName)) continue;
            if (categoryNames == null || categoryNames.length == 0) {
                result.add(name);
            } else {
                for (String category : categoryNames) {
                    if (product.category.equals(category)) {
                        result.add(name);
                        break;
                    }
                }
            }
        }
        return result;
    }

    public void addRating(String productName, String userName, int numStars, String comment) throws SportsException {
        if (numStars < 0 || numStars > 5) throw new SportsException("Stars must be from 0 to 5");
        Product product = products.get(productName);
        if (product == null) throw new SportsException("Unknown product: " + productName);
        product.ratings.add(new Rating(numStars, comment));
    }

    public List<String> getRatingsForProduct(String productName) {
        List<String> result = new ArrayList<>();
        Product product = products.get(productName);
        if (product == null) return result;
        List<Rating> ratings = new ArrayList<>(product.ratings);
        ratings.sort((a, b) -> Integer.compare(b.stars, a.stars));
        for (Rating rating : ratings) result.add(rating.stars + " : " + rating.comment);
        return result;
    }

    public double getStarsOfProduct(String productName) {
        Product product = products.get(productName);
        if (product == null || product.ratings.isEmpty()) return 0;
        int total = 0;
        for (Rating rating : product.ratings) total += rating.stars;
        return (double) total / product.ratings.size();
    }

    public double averageStars() {
        int total = 0;
        int count = 0;
        for (Product product : products.values()) {
            for (Rating rating : product.ratings) {
                total += rating.stars;
                count++;
            }
        }
        return count == 0 ? 0 : (double) total / count;
    }

    public SortedMap<String, Double> starsPerActivity() {
        SortedMap<String, Double> result = new TreeMap<>();
        for (String activity : activities) {
            int total = 0;
            int count = 0;
            for (Product product : products.values()) {
                if (product.activity.equals(activity)) {
                    for (Rating rating : product.ratings) {
                        total += rating.stars;
                        count++;
                    }
                }
            }
            if (count > 0) result.put(activity, (double) total / count);
        }
        return result;
    }

    public SortedMap<Double, List<String>> getProductsPerStars() {
        SortedMap<Double, List<String>> result = new TreeMap<>(Collections.reverseOrder());
        for (String name : products.keySet()) {
            Product product = products.get(name);
            if (product.ratings.isEmpty()) continue;
            double stars = getStarsOfProduct(name);
            if (!result.containsKey(stars)) result.put(stars, new ArrayList<>());
            result.get(stars).add(name);
        }
        return result;
    }
}
