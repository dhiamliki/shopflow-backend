package com.shopflow.seed;

import com.shopflow.entities.*;
import com.shopflow.repositories.*;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
@Profile("dev")
@RequiredArgsConstructor
public class DemoDataSeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DemoDataSeeder.class);

    private final UserRepository userRepository;
    private final SellerProfileRepository sellerProfileRepository;
    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final ProductVariantRepository productVariantRepository;
    private final CouponRepository couponRepository;
    private final AddressRepository addressRepository;
    private final OrderRepository orderRepository;
    private final ReviewRepository reviewRepository;
    private final CartRepository cartRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        seedDemoData();
    }

    private void seedDemoData() {
        clearExistingData();

        Map<String, User> users = seedUsers();
        seedSellerProfiles(users);
        Map<String, Category> categories = seedCategories();
        Map<String, Product> products = seedProducts(users, categories);
        Map<String, Coupon> coupons = seedCoupons();
        Map<String, List<Address>> customerAddresses = seedAddresses(users);
        List<Order> orders = seedOrders(users, customerAddresses, products, coupons);

        applyOrderImpactToInventory(orders);
        seedReviews(orders, products);
        seedCarts(users, products, coupons);

        log.info(
                "Demo data seeded: users={}, sellers={}, customers={}, categories={}, products={}, variants={}, coupons={}, orders={}, reviews={}, addresses={}",
                userRepository.count(),
                userRepository.findAll().stream().filter(u -> u.getRole() == Role.SELLER).count(),
                userRepository.findAll().stream().filter(u -> u.getRole() == Role.CUSTOMER).count(),
                categoryRepository.count(),
                productRepository.count(),
                productVariantRepository.count(),
                couponRepository.count(),
                orderRepository.count(),
                reviewRepository.count(),
                addressRepository.count()
        );
    }

    private void clearExistingData() {
        cartRepository.deleteAll();
        orderRepository.deleteAll();
        reviewRepository.deleteAll();
        productRepository.deleteAll();
        categoryRepository.deleteAll();
        couponRepository.deleteAll();
        sellerProfileRepository.deleteAll();
        addressRepository.deleteAll();
        refreshTokenRepository.deleteAll();
        userRepository.deleteAll();
    }

    private Map<String, User> seedUsers() {
        List<UserSeed> userSeeds = List.of(
                new UserSeed("admin", "admin@shopflow.com", "System", "Admin", Role.ADMIN, "Admin123!"),

                new UserSeed("seller1", "seller1@shopflow.com", "Ava", "Benali", Role.SELLER, "Seller123!"),
                new UserSeed("seller2", "seller2@shopflow.com", "Nour", "Trabelsi", Role.SELLER, "Seller123!"),
                new UserSeed("seller3", "seller3@shopflow.com", "Yasmine", "Mansouri", Role.SELLER, "Seller123!"),
                new UserSeed("seller4", "seller4@shopflow.com", "Karim", "Haddad", Role.SELLER, "Seller123!"),
                new UserSeed("seller5", "seller5@shopflow.com", "Meriem", "Zitouni", Role.SELLER, "Seller123!"),

                new UserSeed("customer1", "customer1@shopflow.com", "Liam", "Farah", Role.CUSTOMER, "Customer123!"),
                new UserSeed("customer2", "customer2@shopflow.com", "Sami", "Ghorbel", Role.CUSTOMER, "Customer123!"),
                new UserSeed("customer3", "customer3@shopflow.com", "Ines", "Jaziri", Role.CUSTOMER, "Customer123!"),
                new UserSeed("customer4", "customer4@shopflow.com", "Rania", "Kallel", Role.CUSTOMER, "Customer123!"),
                new UserSeed("customer5", "customer5@shopflow.com", "Omar", "Ben Youssef", Role.CUSTOMER, "Customer123!"),
                new UserSeed("customer6", "customer6@shopflow.com", "Salma", "Ghannouchi", Role.CUSTOMER, "Customer123!"),
                new UserSeed("customer7", "customer7@shopflow.com", "Youssef", "Mahmoud", Role.CUSTOMER, "Customer123!"),
                new UserSeed("customer8", "customer8@shopflow.com", "Maya", "Brahmi", Role.CUSTOMER, "Customer123!")
        );

        Map<String, User> usersByKey = new LinkedHashMap<>();
        for (UserSeed seed : userSeeds) {
            User user = User.builder()
                    .email(seed.email())
                    .password(passwordEncoder.encode(seed.password()))
                    .firstName(seed.firstName())
                    .lastName(seed.lastName())
                    .role(seed.role())
                    .active(true)
                    .build();
            usersByKey.put(seed.key(), userRepository.save(user));
        }
        return usersByKey;
    }

    private void seedSellerProfiles(Map<String, User> usersByKey) {
        List<SellerProfile> profiles = List.of(
                SellerProfile.builder()
                        .user(usersByKey.get("seller1"))
                        .shopName("NovaTech Hub")
                        .description("Smart devices and premium electronics curated for daily productivity.")
                        .logoUrl("https://images.unsplash.com/photo-1519389950473-47ba0277781c")
                        .rating(4.8)
                        .build(),
                SellerProfile.builder()
                        .user(usersByKey.get("seller2"))
                        .shopName("Mode Avenue")
                        .description("Contemporary fashion, footwear, and accessories for work and weekends.")
                        .logoUrl("https://images.unsplash.com/photo-1441986300917-64674bd600d8")
                        .rating(4.6)
                        .build(),
                SellerProfile.builder()
                        .user(usersByKey.get("seller3"))
                        .shopName("CasaNook Living")
                        .description("Home and kitchen essentials with elegant design and practical quality.")
                        .logoUrl("https://images.unsplash.com/photo-1484154218962-a197022b5858?auto=format&fit=crop&w=1200&q=80")
                        .rating(4.7)
                        .build(),
                SellerProfile.builder()
                        .user(usersByKey.get("seller4"))
                        .shopName("PeakMotion Sports")
                        .description("Fitness gear, outdoor accessories, and training essentials for active lifestyles.")
                        .logoUrl("https://images.unsplash.com/photo-1517649763962-0c623066013b")
                        .rating(4.5)
                        .build(),
                SellerProfile.builder()
                        .user(usersByKey.get("seller5"))
                        .shopName("Bloom & Paper")
                        .description("Beauty favorites, gaming picks, and practical books for growth and leisure.")
                        .logoUrl("https://images.unsplash.com/photo-1521572163474-6864f9cf17ab")
                        .rating(4.4)
                        .build()
        );
        sellerProfileRepository.saveAll(profiles);
    }

    private Map<String, Category> seedCategories() {
        Map<String, Category> categories = new LinkedHashMap<>();

        categories.put("electronics", saveCategory("Electronics", "Connected devices and consumer tech.", null));
        categories.put("phones", saveCategory("Phones", "Smartphones and related accessories.", categories.get("electronics")));
        categories.put("laptops", saveCategory("Laptops", "Portable computers for work and study.", categories.get("electronics")));
        categories.put("audio", saveCategory("Audio", "Headphones, speakers, and listening gear.", categories.get("electronics")));
        categories.put("gaming", saveCategory("Gaming", "Consoles, peripherals, and gaming accessories.", categories.get("electronics")));

        categories.put("fashion", saveCategory("Fashion", "Everyday style and statement pieces.", null));
        categories.put("shoes", saveCategory("Shoes", "Sneakers, heels, and formal footwear.", categories.get("fashion")));
        categories.put("watches", saveCategory("Watches", "Classic and smart watches.", categories.get("fashion")));
        categories.put("accessories", saveCategory("Accessories", "Bags, glasses, and wearable accessories.", categories.get("fashion")));

        categories.put("home", saveCategory("Home & Living", "Furniture and decor for modern spaces.", null));
        categories.put("kitchen", saveCategory("Kitchen", "Cookware, tableware, and meal prep essentials.", categories.get("home")));
        categories.put("decor", saveCategory("Decor", "Lighting and decorative home accents.", categories.get("home")));

        categories.put("beauty", saveCategory("Beauty", "Skincare and cosmetics.", null));
        categories.put("sports", saveCategory("Sports", "Training and outdoor activity gear.", null));
        categories.put("books", saveCategory("Books", "Professional and lifestyle reading.", null));

        return categories;
    }

    private Category saveCategory(String name, String description, Category parent) {
        Category category = Category.builder()
                .name(name)
                .description(description)
                .parent(parent)
                .build();
        return categoryRepository.save(category);
    }

    private Map<String, Product> seedProducts(Map<String, User> usersByKey, Map<String, Category> categoriesByKey) {
        List<ProductSeed> seeds = allProductSeeds();
        Map<String, Product> productsByKey = new LinkedHashMap<>();
        LocalDateTime baseDate = LocalDateTime.now().minusDays(120);

        for (int i = 0; i < seeds.size(); i++) {
            ProductSeed seed = seeds.get(i);
            User seller = usersByKey.get(seed.sellerKey());
            Set<Category> productCategories = seed.categoryKeys().stream()
                    .map(categoriesByKey::get)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toCollection(LinkedHashSet::new));

            Product product = Product.builder()
                    .seller(seller)
                    .name(seed.name())
                    .description(seed.description())
                    .price(seed.price())
                    .promoPrice(seed.promoPrice())
                    .stock(seed.stock())
                    .active(true)
                    .build();
            product.setCategories(productCategories);

            for (int imageIndex = 0; imageIndex < seed.imageUrls().size(); imageIndex++) {
                product.getImages().add(ProductImage.builder()
                        .product(product)
                        .imageUrl(seed.imageUrls().get(imageIndex))
                        .primaryImage(imageIndex == 0)
                        .build());
            }

            for (VariantSeed variantSeed : seed.variants()) {
                product.getVariants().add(ProductVariant.builder()
                        .product(product)
                        .attributeName(variantSeed.attributeName())
                        .attributeValue(variantSeed.attributeValue())
                        .priceDelta(variantSeed.priceDelta())
                        .stock(variantSeed.stock())
                        .build());
            }

            Product saved = productRepository.save(product);
            saved.setCreatedAt(baseDate.plusDays(i * 3L));
            productsByKey.put(seed.key(), saved);
        }

        productRepository.saveAll(productsByKey.values());
        return productsByKey;
    }

    private List<ProductSeed> allProductSeeds() {
        List<ProductSeed> seeds = new ArrayList<>();
        seeds.addAll(techProducts());
        seeds.addAll(fashionProducts());
        seeds.addAll(homeProducts());
        seeds.addAll(sportsProducts());
        seeds.addAll(beautyBookProducts());
        return seeds;
    }

    private List<ProductSeed> techProducts() {
        return List.of(
                product("aero-phone-x1", "seller1", "Aero Phone X1", "6.7-inch flagship smartphone with pro-grade cameras.", 949.0, 849.0, 40,
                        List.of("electronics", "phones"),
                        List.of("https://images.unsplash.com/photo-1511707171634-5f897ff02aa9"),
                        List.of(variant("Storage", "128GB", 0.0, 15), variant("Storage", "256GB", 120.0, 12), variant("Storage", "512GB", 260.0, 8))),
                product("zenith-note-14", "seller1", "Zenith Note 14", "Ultra-light 14-inch laptop for students and hybrid work.", 1299.0, 1149.0, 26,
                        List.of("electronics", "laptops"),
                        List.of("https://images.unsplash.com/photo-1496181133206-80ce9b88a853?auto=format&fit=crop&w=1200&q=80"),
                        List.of(variant("RAM", "16GB", 0.0, 12), variant("RAM", "32GB", 220.0, 7))),
                product("pulsebuds-pro", "seller1", "PulseBuds Pro", "Noise-cancelling earbuds with 30-hour battery life.", 229.0, 189.0, 60,
                        List.of("electronics", "audio"),
                        List.of("https://images.unsplash.com/photo-1588423771073-b8903fbb85b5"),
                        List.of(variant("Color", "Midnight", 0.0, 25), variant("Color", "Ivory", 0.0, 20), variant("Color", "Navy", 0.0, 15))),
                product("orbit-smartwatch-s", "seller1", "Orbit Smartwatch S", "Fitness smartwatch with GPS and heart-rate insights.", 349.0, 299.0, 34,
                        List.of("electronics", "watches"),
                        List.of("https://images.unsplash.com/photo-1523275335684-37898b6baf30"),
                        List.of(variant("Color", "Black", 0.0, 12), variant("Color", "Silver", 20.0, 10))),
                product("gamerforce-keyboard", "seller1", "GamerForce RGB Keyboard", "Mechanical keyboard with hot-swappable switches and RGB.", 139.0, null, 48,
                        List.of("electronics", "gaming"),
                        List.of("https://images.unsplash.com/photo-1618384887929-16ec33fab9ef"),
                        List.of(variant("Switch", "Red", 0.0, 20), variant("Switch", "Blue", 0.0, 16))),
                product("nebula-gaming-mouse", "seller1", "Nebula Gaming Mouse", "Lightweight gaming mouse with programmable side buttons.", 79.0, 69.0, 55,
                        List.of("electronics", "gaming"),
                        List.of("https://images.unsplash.com/photo-1527814050087-3793815479db"),
                        List.of()),
                product("homecam-360", "seller1", "HomeCam 360", "Indoor security camera with motion alerts and night vision.", 119.0, 99.0, 44,
                        List.of("electronics"),
                        List.of("https://images.unsplash.com/photo-1558002038-1055907df827"),
                        List.of()),
                product("fastcharge-65w", "seller1", "FastCharge 65W Adapter", "Dual USB-C wall charger for phones, tablets, and laptops.", 49.0, null, 70,
                        List.of("electronics", "accessories"),
                        List.of("https://images.unsplash.com/photo-1583863788434-e58a36330cf0"),
                        List.of())
        );
    }

    private List<ProductSeed> fashionProducts() {
        return List.of(
                product("urban-runner", "seller2", "Urban Runner Sneakers", "Breathable sneakers with all-day comfort sole.", 129.0, 99.0, 42,
                        List.of("fashion", "shoes"),
                        List.of("https://images.unsplash.com/photo-1542291026-7eec264c27ff"),
                        List.of(variant("Size", "40", 0.0, 8), variant("Size", "41", 0.0, 8), variant("Size", "42", 0.0, 8), variant("Size", "43", 0.0, 8))),
                product("leather-chrono", "seller2", "Leather Chrono Watch", "Minimal stainless watch with genuine leather strap.", 219.0, 179.0, 28,
                        List.of("fashion", "watches"),
                        List.of("https://images.unsplash.com/photo-1523170335258-f5ed11844a49"),
                        List.of(variant("Color", "Brown", 0.0, 10), variant("Color", "Black", 0.0, 10))),
                product("linen-essential-shirt", "seller2", "Linen Essential Shirt", "Relaxed-fit linen shirt for warm weather.", 79.0, null, 50,
                        List.of("fashion"),
                        List.of("https://images.unsplash.com/photo-1521572163474-6864f9cf17ab"),
                        List.of(variant("Size", "S", 0.0, 10), variant("Size", "M", 0.0, 12), variant("Size", "L", 0.0, 12), variant("Size", "XL", 0.0, 10))),
                product("city-backpack", "seller2", "City Commuter Backpack", "Water-resistant backpack with laptop compartment.", 95.0, 79.0, 38,
                        List.of("fashion", "accessories"),
                        List.of("https://images.unsplash.com/photo-1500530855697-b586d89ba3ee"),
                        List.of(variant("Color", "Graphite", 0.0, 14), variant("Color", "Olive", 0.0, 12))),
                product("aura-sunglasses", "seller2", "Aura Polarized Sunglasses", "UV400 polarized sunglasses with lightweight frame.", 65.0, null, 52,
                        List.of("fashion", "accessories"),
                        List.of("https://images.unsplash.com/photo-1511499767150-a48a237f0083"),
                        List.of()),
                product("denim-classic-jacket", "seller2", "Denim Classic Jacket", "Mid-season denim jacket with soft lining.", 149.0, 129.0, 22,
                        List.of("fashion"),
                        List.of("https://images.unsplash.com/photo-1551488831-00ddcb6c6bd3"),
                        List.of(variant("Size", "M", 0.0, 7), variant("Size", "L", 0.0, 7), variant("Size", "XL", 0.0, 6))),
                product("velvet-evening-heels", "seller2", "Velvet Evening Heels", "Elegant heels for events and formal dinners.", 169.0, 139.0, 18,
                        List.of("fashion", "shoes"),
                        List.of("https://images.unsplash.com/photo-1543163521-1bf539c55dd2"),
                        List.of(variant("Size", "37", 0.0, 5), variant("Size", "38", 0.0, 5), variant("Size", "39", 0.0, 4)))
        );
    }

    private List<ProductSeed> homeProducts() {
        return List.of(
                product("nordic-floor-lamp", "seller3", "Nordic Floor Lamp", "Warm ambient floor lamp for living rooms and studios.", 139.0, 109.0, 20,
                        List.of("home", "decor"),
                        List.of("https://images.unsplash.com/photo-1505693416388-ac5ce068fe85"),
                        List.of()),
                product("ceramic-dinner-set", "seller3", "Ceramic Dinner Set (16 pcs)", "Stoneware dinner set for everyday and hosting.", 189.0, 159.0, 24,
                        List.of("home", "kitchen"),
                        List.of("https://images.unsplash.com/photo-1514996937319-344454492b37"),
                        List.of()),
                product("bamboo-organizer", "seller3", "Bamboo Cutlery Organizer", "Expandable organizer for kitchen drawers.", 49.0, null, 45,
                        List.of("home", "kitchen"),
                        List.of("https://images.unsplash.com/photo-1473093295043-cdd812d0e601"),
                        List.of()),
                product("aroma-diffuser", "seller3", "Aroma Diffuser Pro", "Ultrasonic diffuser with timer and soft mood lights.", 89.0, 69.0, 30,
                        List.of("home", "decor"),
                        List.of("https://images.unsplash.com/photo-1513694203232-719a280e022f?auto=format&fit=crop&w=1200&q=80"),
                        List.of()),
                product("memory-foam-pillows", "seller3", "Memory Foam Pillow Pair", "Ergonomic pillow pair for neck and shoulder support.", 119.0, null, 34,
                        List.of("home"),
                        List.of("https://images.unsplash.com/photo-1519710164239-da123dc03ef4?auto=format&fit=crop&w=1200&q=80"),
                        List.of()),
                product("oak-coffee-table", "seller3", "Oak Coffee Table", "Solid oak coffee table with matte finish.", 329.0, 289.0, 14,
                        List.of("home", "decor"),
                        List.of("https://images.unsplash.com/photo-1505691938895-1758d7feb511"),
                        List.of()),
                product("smart-air-fryer", "seller3", "Smart Air Fryer 6L", "Digital air fryer with preset cooking modes.", 169.0, 149.0, 19,
                        List.of("home", "kitchen"),
                        List.of("https://images.unsplash.com/photo-1585518419759-7fe2e0fbf8a6"),
                        List.of())
        );
    }

    private List<ProductSeed> sportsProducts() {
        return List.of(
                product("carbon-bike-helmet", "seller4", "Carbon Road Bike Helmet", "Aero helmet with advanced ventilation channels.", 159.0, 129.0, 26,
                        List.of("sports"),
                        List.of("https://images.unsplash.com/photo-1517649763962-0c623066013b"),
                        List.of(variant("Size", "M", 0.0, 9), variant("Size", "L", 0.0, 9))),
                product("pro-yoga-mat", "seller4", "Pro Yoga Mat", "Non-slip 6mm yoga mat with alignment markers.", 69.0, 55.0, 58,
                        List.of("sports"),
                        List.of("https://images.unsplash.com/photo-1549576490-b0b4831ef60a"),
                        List.of(variant("Color", "Sky Blue", 0.0, 20), variant("Color", "Graphite", 0.0, 20))),
                product("adjustable-dumbbells", "seller4", "Adjustable Dumbbell Set", "Pair of adjustable dumbbells up to 24kg.", 499.0, 429.0, 10,
                        List.of("sports"),
                        List.of("https://images.unsplash.com/photo-1534438327276-14e5300c3a48"),
                        List.of()),
                product("trail-running-backpack", "seller4", "Trail Running Backpack", "Hydration-ready backpack for long runs and hikes.", 109.0, 89.0, 27,
                        List.of("sports", "accessories"),
                        List.of("https://images.unsplash.com/photo-1500534623283-312aade485b7"),
                        List.of()),
                product("smart-bottle", "seller4", "Hydration Smart Bottle", "Insulated smart bottle with temperature sensor.", 79.0, null, 43,
                        List.of("sports"),
                        List.of("https://images.unsplash.com/photo-1523362628745-0c100150b504"),
                        List.of()),
                product("resistance-band-kit", "seller4", "Resistance Band Kit", "Set of 5 resistance bands with accessories.", 45.0, null, 65,
                        List.of("sports"),
                        List.of("https://images.unsplash.com/photo-1599058917212-d750089bc07e"),
                        List.of()),
                product("indoor-spin-bike", "seller4", "Indoor Spin Bike", "Belt-driven spin bike with magnetic resistance.", 799.0, 699.0, 8,
                        List.of("sports"),
                        List.of("https://images.unsplash.com/photo-1579758629938-03607ccdbaba"),
                        List.of())
        );
    }

    private List<ProductSeed> beautyBookProducts() {
        return List.of(
                product("vitamin-c-serum", "seller5", "Vitamin C Brightening Serum", "Daily antioxidant serum for brighter skin tone.", 39.0, 29.0, 70,
                        List.of("beauty"),
                        List.of("https://images.unsplash.com/photo-1556228720-195a672e8a03"),
                        List.of()),
                product("hydra-glow-cream", "seller5", "HydraGlow Moisturizer", "Lightweight moisturizer with hyaluronic acid.", 49.0, null, 62,
                        List.of("beauty"),
                        List.of("https://images.unsplash.com/photo-1619451334792-150fd785ee74"),
                        List.of()),
                product("matte-lip-kit", "seller5", "Matte Lip Kit (5 Shades)", "Long-lasting matte shades for daily wear.", 59.0, 44.0, 36,
                        List.of("beauty"),
                        List.of("https://images.unsplash.com/photo-1522335789203-aabd1fc54bc9"),
                        List.of()),
                product("clean-code-handbook", "seller5", "Clean Code Handbook", "Practical engineering habits for scalable teams.", 42.0, null, 40,
                        List.of("books"),
                        List.of("https://images.unsplash.com/photo-1512820790803-83ca734da794"),
                        List.of()),
                product("design-playbook", "seller5", "Product Design Playbook", "Frameworks for product discovery and user research.", 38.0, 31.0, 38,
                        List.of("books"),
                        List.of("https://images.unsplash.com/photo-1497633762265-9d179a990aa6"),
                        List.of()),
                product("galaxy-trade-boardgame", "seller5", "Galaxy Trade Boardgame", "Strategy board game for 2-6 players.", 74.0, 59.0, 21,
                        List.of("gaming", "books"),
                        List.of("https://images.unsplash.com/photo-1606166325683-e6deb697d301"),
                        List.of()),
                product("wireless-controller-pro", "seller5", "Wireless Controller Pro", "Low-latency controller for PC and console gaming.", 119.0, 99.0, 25,
                        List.of("electronics", "gaming"),
                        List.of("https://images.unsplash.com/photo-1486572788966-cfd3df1f5b42"),
                        List.of(variant("Color", "Black", 0.0, 10), variant("Color", "White", 0.0, 9)))
        );
    }

    private Map<String, Coupon> seedCoupons() {
        LocalDateTime now = LocalDateTime.now();

        List<Coupon> coupons = List.of(
                Coupon.builder()
                        .code("WELCOME10")
                        .type(CouponType.PERCENT)
                        .value(10.0)
                        .minOrderAmount(80.0)
                        .expiresAt(now.plusMonths(6))
                        .maxUsages(1000)
                        .active(true)
                        .build(),
                Coupon.builder()
                        .code("PREMIUM50")
                        .type(CouponType.FIXED)
                        .value(50.0)
                        .minOrderAmount(300.0)
                        .expiresAt(now.plusMonths(8))
                        .maxUsages(400)
                        .active(true)
                        .build(),
                Coupon.builder()
                        .code("SPORT15")
                        .type(CouponType.PERCENT)
                        .value(15.0)
                        .minOrderAmount(120.0)
                        .expiresAt(now.plusMonths(3))
                        .maxUsages(250)
                        .active(true)
                        .build(),
                Coupon.builder()
                        .code("FREESHIP")
                        .type(CouponType.FIXED)
                        .value(12.0)
                        .minOrderAmount(60.0)
                        .expiresAt(now.plusMonths(2))
                        .maxUsages(500)
                        .active(true)
                        .build(),
                Coupon.builder()
                        .code("BEAUTY20")
                        .type(CouponType.PERCENT)
                        .value(20.0)
                        .minOrderAmount(90.0)
                        .expiresAt(now.plusMonths(4))
                        .maxUsages(180)
                        .active(true)
                        .build(),
                Coupon.builder()
                        .code("OLDDEAL")
                        .type(CouponType.PERCENT)
                        .value(25.0)
                        .minOrderAmount(70.0)
                        .expiresAt(now.minusDays(10))
                        .maxUsages(50)
                        .active(true)
                        .build()
        );

        List<Coupon> saved = couponRepository.saveAll(coupons);
        return saved.stream().collect(Collectors.toMap(Coupon::getCode, Function.identity(), (left, right) -> left, LinkedHashMap::new));
    }

    private Map<String, List<Address>> seedAddresses(Map<String, User> usersByKey) {
        Map<String, List<AddressSeed>> rawSeeds = Map.of(
                "customer1", List.of(
                        new AddressSeed("12 Habib Bourguiba Ave", "Tunis", "1001", "Tunisia", true),
                        new AddressSeed("45 El Menzah Street", "Ariana", "2080", "Tunisia", false)
                ),
                "customer2", List.of(
                        new AddressSeed("9 Carthage Road", "Tunis", "1053", "Tunisia", true),
                        new AddressSeed("18 Marina Corniche", "Sousse", "4000", "Tunisia", false)
                ),
                "customer3", List.of(
                        new AddressSeed("77 Ibn Khaldoun", "Sfax", "3000", "Tunisia", true),
                        new AddressSeed("5 Route de La Marsa", "La Marsa", "2070", "Tunisia", false)
                ),
                "customer4", List.of(
                        new AddressSeed("31 Palm Residence", "Nabeul", "8000", "Tunisia", true),
                        new AddressSeed("21 Bizerte Center", "Bizerte", "7000", "Tunisia", false)
                ),
                "customer5", List.of(
                        new AddressSeed("4 Medina Gate", "Kairouan", "3100", "Tunisia", true),
                        new AddressSeed("11 Olive Street", "Sousse", "4050", "Tunisia", false)
                ),
                "customer6", List.of(
                        new AddressSeed("102 Andalus Block", "Tunis", "2046", "Tunisia", true),
                        new AddressSeed("66 Djerba Coast", "Houmt Souk", "4180", "Tunisia", false)
                ),
                "customer7", List.of(
                        new AddressSeed("8 Jasmine Park", "Monastir", "5000", "Tunisia", true),
                        new AddressSeed("91 University Lane", "Sfax", "3027", "Tunisia", false)
                ),
                "customer8", List.of(
                        new AddressSeed("3 Business Bay", "Tunis", "1068", "Tunisia", true),
                        new AddressSeed("120 Horizon District", "Gabes", "6000", "Tunisia", false)
                )
        );

        Map<String, List<Address>> addressesByCustomerKey = new LinkedHashMap<>();
        for (Map.Entry<String, List<AddressSeed>> entry : rawSeeds.entrySet()) {
            User customer = usersByKey.get(entry.getKey());
            List<Address> addresses = new ArrayList<>();
            for (AddressSeed seed : entry.getValue()) {
                Address address = Address.builder()
                        .user(customer)
                        .street(seed.street())
                        .city(seed.city())
                        .postalCode(seed.postalCode())
                        .country(seed.country())
                        .principal(seed.principal())
                        .build();
                addresses.add(addressRepository.save(address));
            }
            addressesByCustomerKey.put(entry.getKey(), addresses);
        }
        return addressesByCustomerKey;
    }

    private List<Order> seedOrders(
            Map<String, User> usersByKey,
            Map<String, List<Address>> addressesByCustomerKey,
            Map<String, Product> productsByKey,
            Map<String, Coupon> couponsByCode
    ) {
        AtomicInteger orderSequence = new AtomicInteger(1);
        List<OrderSeed> seeds = orderSeeds();
        List<Order> orders = new ArrayList<>();
        Map<String, Integer> couponUsages = new HashMap<>();

        for (OrderSeed seed : seeds) {
            User customer = usersByKey.get(seed.customerKey());
            Address shippingAddress = addressesByCustomerKey.get(seed.customerKey()).get(seed.addressIndex());
            Coupon coupon = seed.couponCode() == null ? null : couponsByCode.get(seed.couponCode());
            LocalDateTime createdAt = LocalDateTime.now().minusDays(seed.daysAgo());

            Order order = Order.builder()
                    .orderNumber(String.format("SF-2026-%05d", orderSequence.getAndIncrement()))
                    .customer(customer)
                    .status(seed.status())
                    .shippingAddress(shippingAddress)
                    .appliedCouponCode(coupon != null ? coupon.getCode() : null)
                    .refunded(seed.refunded())
                    .isNew(false)
                    .build();

            double subtotal = 0.0;
            for (OrderLineSeed line : seed.lines()) {
                Product product = productsByKey.get(line.productKey());
                ProductVariant variant = resolveVariant(product, line.variantValue());
                double unitPrice = effectiveUnitPrice(product, variant);
                double lineTotal = unitPrice * line.quantity();
                subtotal += lineTotal;

                order.getItems().add(OrderItem.builder()
                        .order(order)
                        .product(product)
                        .variant(variant)
                        .quantity(line.quantity())
                        .unitPrice(roundCurrency(unitPrice))
                        .totalPrice(roundCurrency(lineTotal))
                        .build());
            }

            double discount = computeCouponDiscount(subtotal, coupon, createdAt);
            double shippingFee = (subtotal - discount) >= 200.0 ? 0.0 : 12.0;
            double totalAmount = subtotal - discount + shippingFee;

            order.setSubtotal(roundCurrency(subtotal));
            order.setDiscountAmount(roundCurrency(discount));
            order.setShippingFee(roundCurrency(shippingFee));
            order.setTotalTtc(roundCurrency(totalAmount));
            order.setTotalAmount(roundCurrency(totalAmount));
            order.setRefundAmount(seed.refunded() ? roundCurrency(totalAmount) : 0.0);

            Order saved = orderRepository.save(order);
            saved.setCreatedAt(createdAt);
            saved.setStatusUpdatedAt(createdAt.plusHours(8));
            saved.setNew(false);
            orders.add(saved);

            if (coupon != null && seed.status() != OrderStatus.CANCELLED) {
                couponUsages.merge(coupon.getCode(), 1, Integer::sum);
            }
        }

        for (Map.Entry<String, Integer> entry : couponUsages.entrySet()) {
            Coupon coupon = couponsByCode.get(entry.getKey());
            if (coupon != null) {
                coupon.setCurrentUsages(entry.getValue());
            }
        }
        couponRepository.saveAll(couponsByCode.values());
        return orderRepository.saveAll(orders);
    }

    private List<OrderSeed> orderSeeds() {
        return List.of(
                new OrderSeed("customer1", 0, OrderStatus.DELIVERED, "WELCOME10", 78, false, List.of(
                        line("aero-phone-x1", "256GB", 1),
                        line("fastcharge-65w", null, 1)
                )),
                new OrderSeed("customer2", 0, OrderStatus.DELIVERED, "PREMIUM50", 74, false, List.of(
                        line("zenith-note-14", "16GB", 1),
                        line("city-backpack", "Graphite", 1)
                )),
                new OrderSeed("customer3", 0, OrderStatus.SHIPPED, "SPORT15", 69, false, List.of(
                        line("carbon-bike-helmet", "M", 1),
                        line("pro-yoga-mat", "Graphite", 1),
                        line("smart-bottle", null, 1)
                )),
                new OrderSeed("customer4", 1, OrderStatus.PROCESSING, "FREESHIP", 63, false, List.of(
                        line("ceramic-dinner-set", null, 1),
                        line("aroma-diffuser", null, 1)
                )),
                new OrderSeed("customer5", 0, OrderStatus.PAID, null, 59, false, List.of(
                        line("urban-runner", "42", 1),
                        line("linen-essential-shirt", "L", 2)
                )),
                new OrderSeed("customer6", 0, OrderStatus.PENDING, "WELCOME10", 55, false, List.of(
                        line("wireless-controller-pro", "Black", 1),
                        line("galaxy-trade-boardgame", null, 1)
                )),
                new OrderSeed("customer7", 1, OrderStatus.CANCELLED, "PREMIUM50", 51, true, List.of(
                        line("indoor-spin-bike", null, 1)
                )),
                new OrderSeed("customer8", 0, OrderStatus.DELIVERED, "BEAUTY20", 47, false, List.of(
                        line("vitamin-c-serum", null, 2),
                        line("hydra-glow-cream", null, 1),
                        line("matte-lip-kit", null, 1)
                )),
                new OrderSeed("customer1", 1, OrderStatus.DELIVERED, null, 44, false, List.of(
                        line("nordic-floor-lamp", null, 1),
                        line("oak-coffee-table", null, 1)
                )),
                new OrderSeed("customer2", 1, OrderStatus.SHIPPED, "WELCOME10", 41, false, List.of(
                        line("pulsebuds-pro", "Midnight", 1),
                        line("homecam-360", null, 1)
                )),
                new OrderSeed("customer3", 1, OrderStatus.PAID, null, 38, false, List.of(
                        line("denim-classic-jacket", "L", 1),
                        line("aura-sunglasses", null, 1)
                )),
                new OrderSeed("customer4", 0, OrderStatus.DELIVERED, "FREESHIP", 35, false, List.of(
                        line("smart-air-fryer", null, 1),
                        line("bamboo-organizer", null, 1)
                )),
                new OrderSeed("customer5", 1, OrderStatus.DELIVERED, "SPORT15", 32, false, List.of(
                        line("adjustable-dumbbells", null, 1),
                        line("resistance-band-kit", null, 1)
                )),
                new OrderSeed("customer6", 1, OrderStatus.CANCELLED, null, 29, false, List.of(
                        line("aero-phone-x1", "512GB", 1),
                        line("orbit-smartwatch-s", "Silver", 1)
                )),
                new OrderSeed("customer7", 0, OrderStatus.PROCESSING, "WELCOME10", 26, false, List.of(
                        line("nebula-gaming-mouse", null, 1),
                        line("gamerforce-keyboard", "Red", 1),
                        line("wireless-controller-pro", "White", 1)
                )),
                new OrderSeed("customer8", 1, OrderStatus.DELIVERED, null, 23, false, List.of(
                        line("clean-code-handbook", null, 1),
                        line("design-playbook", null, 1)
                )),
                new OrderSeed("customer1", 0, OrderStatus.SHIPPED, "WELCOME10", 20, false, List.of(
                        line("leather-chrono", "Black", 1),
                        line("velvet-evening-heels", "38", 1)
                )),
                new OrderSeed("customer2", 0, OrderStatus.PAID, "PREMIUM50", 18, false, List.of(
                        line("zenith-note-14", "32GB", 1),
                        line("pulsebuds-pro", "Ivory", 1)
                )),
                new OrderSeed("customer3", 0, OrderStatus.PENDING, null, 16, false, List.of(
                        line("trail-running-backpack", null, 1),
                        line("pro-yoga-mat", "Sky Blue", 1)
                )),
                new OrderSeed("customer4", 1, OrderStatus.DELIVERED, "FREESHIP", 14, false, List.of(
                        line("memory-foam-pillows", null, 1),
                        line("aroma-diffuser", null, 1)
                )),
                new OrderSeed("customer5", 0, OrderStatus.DELIVERED, "WELCOME10", 11, false, List.of(
                        line("urban-runner", "41", 1),
                        line("city-backpack", "Olive", 1),
                        line("aura-sunglasses", null, 1)
                )),
                new OrderSeed("customer6", 0, OrderStatus.PROCESSING, "SPORT15", 9, false, List.of(
                        line("carbon-bike-helmet", "L", 1),
                        line("trail-running-backpack", null, 1)
                )),
                new OrderSeed("customer7", 1, OrderStatus.DELIVERED, "BEAUTY20", 6, false, List.of(
                        line("vitamin-c-serum", null, 1),
                        line("hydra-glow-cream", null, 1)
                )),
                new OrderSeed("customer8", 0, OrderStatus.PAID, null, 3, false, List.of(
                        line("orbit-smartwatch-s", "Black", 1),
                        line("fastcharge-65w", null, 2)
                ))
        );
    }

    private void applyOrderImpactToInventory(List<Order> orders) {
        Map<Long, Product> productsById = productRepository.findAll().stream()
                .collect(Collectors.toMap(Product::getId, Function.identity()));
        Map<Long, ProductVariant> variantsById = productVariantRepository.findAll().stream()
                .collect(Collectors.toMap(ProductVariant::getId, Function.identity()));

        for (Product product : productsById.values()) {
            product.setSalesCount(0L);
        }

        for (Order order : orders) {
            if (order.getStatus() == OrderStatus.CANCELLED) {
                continue;
            }

            for (OrderItem item : order.getItems()) {
                Product product = productsById.get(item.getProduct().getId());
                product.setSalesCount(product.getSalesCount() + item.getQuantity());

                if (item.getVariant() != null) {
                    ProductVariant variant = variantsById.get(item.getVariant().getId());
                    variant.setStock(Math.max(0, variant.getStock() - item.getQuantity()));
                } else {
                    product.setStock(Math.max(0, product.getStock() - item.getQuantity()));
                }
            }
        }

        productVariantRepository.saveAll(variantsById.values());
        productRepository.saveAll(productsById.values());
    }

    private void seedReviews(List<Order> orders, Map<String, Product> productsByKey) {
        List<Order> deliveredOrders = orders.stream()
                .filter(order -> order.getStatus() == OrderStatus.DELIVERED)
                .toList();

        List<String> comments = List.of(
                "Excellent quality and exactly as described.",
                "Very good value for the price.",
                "Shipping was fast and packaging was secure.",
                "Fits perfectly and feels premium.",
                "Battery life is impressive for daily use.",
                "Would definitely recommend this product.",
                "Solid build quality and smooth performance.",
                "Looks even better in person.",
                "Great support from the seller.",
                "Happy with this purchase for everyday use."
        );

        List<Review> reviews = new ArrayList<>();
        int commentIndex = 0;
        int ratingCursor = 0;

        for (Order order : deliveredOrders) {
            for (OrderItem item : order.getItems()) {
                int rating = switch (ratingCursor % 5) {
                    case 0 -> 5;
                    case 1 -> 4;
                    case 2 -> 5;
                    case 3 -> 4;
                    default -> 3;
                };
                ratingCursor++;

                Review review = Review.builder()
                        .product(item.getProduct())
                        .user(order.getCustomer())
                        .rating(rating)
                        .comment(comments.get(commentIndex % comments.size()))
                        .approved(true)
                        .build();
                commentIndex++;
                reviews.add(reviewRepository.save(review));
            }
        }

        List<Review> pendingReviews = List.of(
                Review.builder()
                        .product(productsByKey.get("aero-phone-x1"))
                        .user(deliveredOrders.get(0).getCustomer())
                        .rating(4)
                        .comment("Performance is great, but I wish the box included a charging brick.")
                        .approved(false)
                        .build(),
                Review.builder()
                        .product(productsByKey.get("urban-runner"))
                        .user(deliveredOrders.get(1).getCustomer())
                        .rating(3)
                        .comment("Comfortable overall, but size runs slightly small.")
                        .approved(false)
                        .build(),
                Review.builder()
                        .product(productsByKey.get("pro-yoga-mat"))
                        .user(deliveredOrders.get(2).getCustomer())
                        .rating(5)
                        .comment("Excellent grip and great cushioning for long sessions.")
                        .approved(false)
                        .build()
        );
        reviews.addAll(reviewRepository.saveAll(pendingReviews));

        for (int i = 0; i < reviews.size(); i++) {
            Review review = reviews.get(i);
            review.setCreatedAt(LocalDateTime.now().minusDays(90L - i));
        }
        reviewRepository.saveAll(reviews);
    }

    private void seedCarts(Map<String, User> usersByKey, Map<String, Product> productsByKey, Map<String, Coupon> couponsByCode) {
        List<Cart> carts = new ArrayList<>();

        carts.add(buildCart(
                usersByKey.get("customer6"),
                couponsByCode.get("WELCOME10"),
                List.of(
                        new CartLineSeed("pulsebuds-pro", "Navy", 1),
                        new CartLineSeed("linen-essential-shirt", "M", 1),
                        new CartLineSeed("vitamin-c-serum", null, 1)
                ),
                productsByKey
        ));

        carts.add(buildCart(
                usersByKey.get("customer7"),
                couponsByCode.get("FREESHIP"),
                List.of(
                        new CartLineSeed("trail-running-backpack", null, 1),
                        new CartLineSeed("smart-bottle", null, 2)
                ),
                productsByKey
        ));

        carts.add(buildCart(
                usersByKey.get("customer8"),
                null,
                List.of(
                        new CartLineSeed("design-playbook", null, 1),
                        new CartLineSeed("wireless-controller-pro", "Black", 1)
                ),
                productsByKey
        ));

        cartRepository.saveAll(carts);
    }

    private Cart buildCart(User customer, Coupon coupon, List<CartLineSeed> lines, Map<String, Product> productsByKey) {
        Cart cart = Cart.builder()
                .user(customer)
                .coupon(coupon)
                .build();

        for (CartLineSeed line : lines) {
            Product product = productsByKey.get(line.productKey());
            ProductVariant variant = resolveVariant(product, line.variantValue());
            cart.getItems().add(CartItem.builder()
                    .cart(cart)
                    .product(product)
                    .variant(variant)
                    .quantity(line.quantity())
                    .build());
        }
        return cart;
    }

    private ProductVariant resolveVariant(Product product, String variantValue) {
        if (variantValue == null || product.getVariants().isEmpty()) {
            return null;
        }
        return product.getVariants().stream()
                .filter(variant -> variant.getAttributeValue().equalsIgnoreCase(variantValue))
                .findFirst()
                .orElse(null);
    }

    private double effectiveUnitPrice(Product product, ProductVariant variant) {
        double base = product.getPromoPrice() != null && product.getPromoPrice() < product.getPrice()
                ? product.getPromoPrice()
                : product.getPrice();
        if (variant != null && variant.getPriceDelta() != null) {
            base += variant.getPriceDelta();
        }
        return roundCurrency(base);
    }

    private double computeCouponDiscount(double subtotal, Coupon coupon, LocalDateTime orderDate) {
        if (coupon == null) {
            return 0.0;
        }
        if (!coupon.isActive()) {
            return 0.0;
        }
        if (coupon.getExpiresAt() != null && coupon.getExpiresAt().isBefore(orderDate)) {
            return 0.0;
        }
        if (subtotal < coupon.getMinOrderAmount()) {
            return 0.0;
        }
        double rawDiscount = switch (coupon.getType()) {
            case FIXED -> Math.min(coupon.getValue(), subtotal);
            case PERCENT -> subtotal * (coupon.getValue() / 100.0);
        };
        return roundCurrency(rawDiscount);
    }

    private double roundCurrency(double value) {
        return Math.round(value * 100.0) / 100.0;
    }

    private ProductSeed product(
            String key,
            String sellerKey,
            String name,
            String description,
            double price,
            Double promoPrice,
            int stock,
            List<String> categoryKeys,
            List<String> imageUrls,
            List<VariantSeed> variants
    ) {
        return new ProductSeed(key, sellerKey, name, description, price, promoPrice, stock, categoryKeys, imageUrls, variants);
    }

    private VariantSeed variant(String attributeName, String attributeValue, double priceDelta, int stock) {
        return new VariantSeed(attributeName, attributeValue, priceDelta, stock);
    }

    private OrderLineSeed line(String productKey, String variantValue, int quantity) {
        return new OrderLineSeed(productKey, variantValue, quantity);
    }

    private record UserSeed(String key, String email, String firstName, String lastName, Role role, String password) {
    }

    private record AddressSeed(String street, String city, String postalCode, String country, boolean principal) {
    }

    private record ProductSeed(
            String key,
            String sellerKey,
            String name,
            String description,
            double price,
            Double promoPrice,
            int stock,
            List<String> categoryKeys,
            List<String> imageUrls,
            List<VariantSeed> variants
    ) {
    }

    private record VariantSeed(String attributeName, String attributeValue, double priceDelta, int stock) {
    }

    private record OrderSeed(
            String customerKey,
            int addressIndex,
            OrderStatus status,
            String couponCode,
            int daysAgo,
            boolean refunded,
            List<OrderLineSeed> lines
    ) {
    }

    private record OrderLineSeed(String productKey, String variantValue, int quantity) {
    }

    private record CartLineSeed(String productKey, String variantValue, int quantity) {
    }
}
