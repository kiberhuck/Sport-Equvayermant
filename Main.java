public class Main {
    public static void main(String[] args) throws SportsException {
        Sports portal = new Sports();
        portal.defineActivities("Trekking", "Running", "Swimming");

        portal.addCategory("Clothing", "Trekking", "Running");
        portal.addCategory("Swimwear", "Swimming");

        portal.addProduct("Trail shorts", "Trekking", "Clothing");
        portal.addProduct("Racing swimsuit", "Swimming", "Swimwear");

        portal.addRating("Trail shorts", "Ali", 5, "Comfortable on long hikes");
        portal.addRating("Trail shorts", "Malika", 4, "Good quality");
        portal.addRating("Racing swimsuit", "Ali", 0, "Poor fit");

        System.out.println("Activities: " + portal.getActivities());
        System.out.println("Clothing products: " + portal.getProductsForCategory("Clothing"));
        System.out.println("Trail shorts ratings: " + portal.getRatingsForProduct("Trail shorts"));
        System.out.println("Average rating: " + portal.getStarsOfProduct("Trail shorts"));
        System.out.println("Ratings by activity: " + portal.starsPerActivity());
    }
}
