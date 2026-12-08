package com.fooddelivery.config;

import com.fooddelivery.model.*;
import com.fooddelivery.repository.*;
import com.fooddelivery.util.Role;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner init(UserRepository userRepo, RestaurantRepository restaurantRepo,
                           CategoryRepository categoryRepo, MenuItemRepository menuItemRepo,
                           DeliveryPartnerRepository partnerRepo, PromoCodeRepository promoRepo,
                           PasswordEncoder encoder) {
        return args -> {
            if (userRepo.count() > 0) return;

            // Admin
            User admin = new User("admin@food.com", encoder.encode("admin123"), "Admin User", Role.ADMIN);
            admin.setPhone("9999999999");
            userRepo.save(admin);

            // Customers
            User customer1 = new User("john@example.com", encoder.encode("password"), "John Smith", Role.CUSTOMER);
            customer1.setPhone("1111111111");
            customer1.setAddress("123 Main Street");
            customer1.setArea("Downtown");
            customer1.setCity("Hyderabad");
            customer1.setPincode("500001");
            userRepo.save(customer1);

            User customer2 = new User("sarah@example.com", encoder.encode("password"), "Sarah Johnson", Role.CUSTOMER);
            customer2.setPhone("2222222222");
            customer2.setAddress("456 Oak Avenue");
            customer2.setArea("Banjara Hills");
            customer2.setCity("Hyderabad");
            customer2.setPincode("500034");
            userRepo.save(customer2);

            // Restaurant owners
            User restOwner1 = new User("pizza@palace.com", encoder.encode("password"), "Pizza Palace Owner", Role.RESTAURANT);
            userRepo.save(restOwner1);

            User restOwner2 = new User("sushi@master.com", encoder.encode("password"), "Sushi Master Owner", Role.RESTAURANT);
            userRepo.save(restOwner2);

            User restOwner3 = new User("burger@house.com", encoder.encode("password"), "Burger House Owner", Role.RESTAURANT);
            userRepo.save(restOwner3);

            // Delivery partners
            User del1 = new User("mike@delivery.com", encoder.encode("password"), "Mike Johnson", Role.DELIVERY);
            del1.setPhone("3333333333");
            userRepo.save(del1);

            User del2 = new User("amy@delivery.com", encoder.encode("password"), "Amy Smith", Role.DELIVERY);
            del2.setPhone("4444444444");
            userRepo.save(del2);

            DeliveryPartner p1 = new DeliveryPartner();
            p1.setUser(del1);
            p1.setVehicleType("Scooter");
            p1.setLicenseNumber("DL-2024-001");
            p1.setAvailable(true);
            p1.setCurrentLocation("Downtown");
            p1.setRating(4.8);
            partnerRepo.save(p1);

            DeliveryPartner p2 = new DeliveryPartner();
            p2.setUser(del2);
            p2.setVehicleType("Car");
            p2.setLicenseNumber("DL-2024-002");
            p2.setAvailable(true);
            p2.setCurrentLocation("Uptown");
            p2.setRating(4.9);
            partnerRepo.save(p2);

            // Restaurants
            Restaurant r1 = new Restaurant();
            r1.setName("Pizza Palace");
            r1.setDescription("Authentic Italian pizzas and pastas");
            r1.setCuisine("Italian");
            r1.setAddress("10 Pizza Lane");
            r1.setPhone("555-0101");
            r1.setRating(4.7);
            r1.setImageUrl("https://images.unsplash.com/photo-1513104890138-7c749659a591?w=600https://via.placeholder.com/300x200?text=Pizza+Palaceh=400https://via.placeholder.com/300x200?text=Pizza+Palacefit=crop");
            r1.setActive(true);
            r1.setOwner(restOwner1);
            restaurantRepo.save(r1);

            Restaurant r2 = new Restaurant();
            r2.setName("Sushi Master");
            r2.setDescription("Fresh sushi and Japanese cuisine");
            r2.setCuisine("Japanese");
            r2.setAddress("22 Sushi Street");
            r2.setPhone("555-0202");
            r2.setRating(4.9);
            r2.setImageUrl("https://images.unsplash.com/photo-1579871494447-9811cf80d66c?w=600https://via.placeholder.com/300x200?text=Sushi+Masterh=400https://via.placeholder.com/300x200?text=Sushi+Masterfit=crop");
            r2.setActive(true);
            r2.setOwner(restOwner2);
            restaurantRepo.save(r2);

            Restaurant r3 = new Restaurant();
            r3.setName("Burger House");
            r3.setDescription("Juicy burgers and American classics");
            r3.setCuisine("American");
            r3.setAddress("5 Burger Blvd");
            r3.setPhone("555-0303");
            r3.setRating(4.5);
            r3.setImageUrl("https://images.unsplash.com/photo-1568901346375-23c9450c58cd?w=600https://via.placeholder.com/300x200?text=Burger+Househ=400https://via.placeholder.com/300x200?text=Burger+Housefit=crop");
            r3.setActive(true);
            r3.setOwner(restOwner3);
            restaurantRepo.save(r3);

            Restaurant r4 = new Restaurant();
            r4.setName("Thai Spice");
            r4.setDescription("Spicy Thai dishes and curries");
            r4.setCuisine("Thai");
            r4.setAddress("8 Spice Road");
            r4.setPhone("555-0404");
            r4.setRating(4.6);
            r4.setImageUrl("https://images.unsplash.com/photo-1559314809-0d155014e29e?w=600https://via.placeholder.com/300x200?text=Thai+Spiceh=400https://via.placeholder.com/300x200?text=Thai+Spicefit=crop");
            r4.setActive(true);
            restaurantRepo.save(r4);

            // Categories & Menu for Pizza Palace
            Category pizzaCat = new Category();
            pizzaCat.setRestaurant(r1);
            pizzaCat.setName("Pizzas");
            pizzaCat.setDescription("Our signature pizzas");
            categoryRepo.save(pizzaCat);

            MenuItem m1 = new MenuItem();
            m1.setRestaurant(r1);
            m1.setCategory(pizzaCat);
            m1.setName("Margherita Pizza");
            m1.setDescription("Classic tomato, mozzarella, basil");
            m1.setPrice(new BigDecimal("14.99"));
            m1.setPreparationTime(20);
            m1.setAvailable(true);
            m1.setImageUrl("https://images.unsplash.com/photo-1574071318508-1cdbab80d264?w=400&h=300&fit=crop");
            menuItemRepo.save(m1);

            MenuItem m2 = new MenuItem();
            m2.setRestaurant(r1);
            m2.setCategory(pizzaCat);
            m2.setName("Pepperoni Pizza");
            m2.setDescription("Pepperoni, mozzarella, tomato sauce");
            m2.setPrice(new BigDecimal("16.99"));
            m2.setPreparationTime(22);
            m2.setAvailable(true);
            m2.setImageUrl("https://images.unsplash.com/photo-1628840042765-356cda07504e?w=400&h=300&fit=crop");
            menuItemRepo.save(m2);

            // Sushi
            Category sushiCat = new Category();
            sushiCat.setRestaurant(r2);
            sushiCat.setName("Rolls");
            categoryRepo.save(sushiCat);

            MenuItem m3 = new MenuItem();
            m3.setRestaurant(r2);
            m3.setCategory(sushiCat);
            m3.setName("California Roll");
            m3.setDescription("Crab, avocado, cucumber");
            m3.setPrice(new BigDecimal("12.99"));
            m3.setPreparationTime(15);
            m3.setAvailable(true);
            m3.setImageUrl("https://images.unsplash.com/photo-1579584425555-c3ce17fd4351?w=400&h=300&fit=crop");
            menuItemRepo.save(m3);

            MenuItem m4 = new MenuItem();
            m4.setRestaurant(r2);
            m4.setCategory(sushiCat);
            m4.setName("Salmon Nigiri");
            m4.setDescription("Fresh salmon over rice");
            m4.setPrice(new BigDecimal("9.99"));
            m4.setPreparationTime(10);
            m4.setAvailable(true);
            m4.setImageUrl("https://images.unsplash.com/photo-1617196034796-73dfa7b1fd56?w=400&h=300&fit=crop");
            menuItemRepo.save(m4);

            // Burger
            Category burgerCat = new Category();
            burgerCat.setRestaurant(r3);
            burgerCat.setName("Burgers");
            categoryRepo.save(burgerCat);

            MenuItem m5 = new MenuItem();
            m5.setRestaurant(r3);
            m5.setCategory(burgerCat);
            m5.setName("Classic Burger");
            m5.setDescription("Beef patty, lettuce, tomato, cheese");
            m5.setPrice(new BigDecimal("9.99"));
            m5.setPreparationTime(15);
            m5.setAvailable(true);
            m5.setImageUrl("https://images.unsplash.com/photo-1568901346375-23c9450c58cd?w=400&h=300&fit=crop");
            menuItemRepo.save(m5);

            MenuItem m6 = new MenuItem();
            m6.setRestaurant(r3);
            m6.setCategory(burgerCat);
            m6.setName("Double Cheese Burger");
            m6.setDescription("Two patties, double cheese");
            m6.setPrice(new BigDecimal("13.99"));
            m6.setPreparationTime(18);
            m6.setAvailable(true);
            m6.setImageUrl("https://images.unsplash.com/photo-1553979459-d2229ba7433b?w=400&h=300&fit=crop");
            menuItemRepo.save(m6);

            // Thai
            Category thaiCat = new Category();
            thaiCat.setRestaurant(r4);
            thaiCat.setName("Main Course");
            categoryRepo.save(thaiCat);

            MenuItem m7 = new MenuItem();
            m7.setRestaurant(r4);
            m7.setCategory(thaiCat);
            m7.setName("Pad Thai");
            m7.setDescription("Stir-fried rice noodles with shrimp");
            m7.setPrice(new BigDecimal("14.50"));
            m7.setPreparationTime(20);
            m7.setAvailable(true);
            m7.setImageUrl("https://images.unsplash.com/photo-1559314809-0d155014e29e?w=400&h=300&fit=crop");
            menuItemRepo.save(m7);

            MenuItem m8 = new MenuItem();
            m8.setRestaurant(r4);
            m8.setCategory(thaiCat);
            m8.setName("Green Curry");
            m8.setDescription("Spicy green curry with chicken");
            m8.setPrice(new BigDecimal("15.99"));
            m8.setPreparationTime(25);
            m8.setAvailable(true);
            m8.setImageUrl("https://images.unsplash.com/photo-1455619452474-d2be8b1e70cd?w=400&h=300&fit=crop");
            menuItemRepo.save(m8);


            Restaurant r5 = new Restaurant();
            r5.setName("Biryani House");
            r5.setDescription("Authentic Hyderabadi biryani and kebabs");
            r5.setCuisine("Indian");
            r5.setAddress("12 Nampally Road");
            r5.setPhone("555-0505");
            r5.setRating(4.8);
            r5.setImageUrl("https://images.unsplash.com/photo-1589302168068-964664d93dc0?w=600&h=400&fit=crop");
            r5.setActive(true);
            restaurantRepo.save(r5);

            Restaurant r6 = new Restaurant();
            r6.setName("Cafe Mocha");
            r6.setDescription("Coffee, desserts and light bites");
            r6.setCuisine("Cafe");
            r6.setAddress("88 Jubilee Hills");
            r6.setPhone("555-0606");
            r6.setRating(4.4);
            r6.setImageUrl("https://images.unsplash.com/photo-1495474472287-4d71bcdd2085?w=600&h=400&fit=crop");
            r6.setActive(true);
            restaurantRepo.save(r6);

            Category biryaniCat = new Category();
            biryaniCat.setRestaurant(r5);
            biryaniCat.setName("Biryani");
            categoryRepo.save(biryaniCat);

            MenuItem m9 = new MenuItem();
            m9.setRestaurant(r5);
            m9.setCategory(biryaniCat);
            m9.setName("Chicken Biryani");
            m9.setDescription("Hyderabadi dum biryani with raita");
            m9.setPrice(new BigDecimal("18.99"));
            m9.setPreparationTime(30);
            m9.setAvailable(true);
            m9.setImageUrl("https://images.unsplash.com/photo-1589302168068-964664d93dc0?w=400&h=300&fit=crop");
            menuItemRepo.save(m9);

            MenuItem m10 = new MenuItem();
            m10.setRestaurant(r5);
            m10.setCategory(biryaniCat);
            m10.setName("Mutton Biryani");
            m10.setDescription("Slow-cooked mutton biryani");
            m10.setPrice(new BigDecimal("22.99"));
            m10.setPreparationTime(35);
            m10.setAvailable(true);
            m10.setImageUrl("https://images.unsplash.com/photo-1563379926898-05f4575a45d8?w=400&h=300&fit=crop");
            menuItemRepo.save(m10);

            Category cafeCat = new Category();
            cafeCat.setRestaurant(r6);
            cafeCat.setName("Beverages & Desserts");
            categoryRepo.save(cafeCat);

            MenuItem m11 = new MenuItem();
            m11.setRestaurant(r6);
            m11.setCategory(cafeCat);
            m11.setName("Cappuccino");
            m11.setDescription("Classic Italian cappuccino");
            m11.setPrice(new BigDecimal("4.99"));
            m11.setPreparationTime(8);
            m11.setAvailable(true);
            m11.setImageUrl("https://images.unsplash.com/photo-1572442388796-11668a67e53d?w=400&h=300&fit=crop");
            menuItemRepo.save(m11);

            MenuItem m12 = new MenuItem();
            m12.setRestaurant(r6);
            m12.setCategory(cafeCat);
            m12.setName("Chocolate Brownie");
            m12.setDescription("Warm brownie with ice cream");
            m12.setPrice(new BigDecimal("6.49"));
            m12.setPreparationTime(10);
            m12.setAvailable(true);
            m12.setImageUrl("https://images.unsplash.com/photo-1606313564200-e75d5e30476c?w=400&h=300&fit=crop");
            menuItemRepo.save(m12);

            // Promo
            PromoCode promo = new PromoCode();
            promo.setCode("WELCOME10");
            promo.setDiscountPercentage(new BigDecimal("10"));
            promo.setValidFrom(LocalDateTime.now().minusDays(1));
            promo.setValidTo(LocalDateTime.now().plusMonths(3));
            promo.setMaxUses(100);
            promo.setActive(true);
            promoRepo.save(promo);

            System.out.println("=== Sample data loaded successfully ===");
            System.out.println("Admin: admin@food.com / admin123");
            System.out.println("Customer: john@example.com / password");
            System.out.println("Restaurant: pizza@palace.com / password");
            System.out.println("Delivery: mike@delivery.com / password");
        };
    }
}
