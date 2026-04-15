INSERT INTO users (id, email, password, first_name, last_name, role, active, created_at) VALUES
(1, 'admin@shopflow.com', '{noop}Admin123!', 'System', 'Admin', 'ADMIN', true, CURRENT_TIMESTAMP),
(2, 'seller@shopflow.com', '{noop}Seller123!', 'Ava', 'Seller', 'SELLER', true, CURRENT_TIMESTAMP),
(3, 'customer@shopflow.com', '{noop}Customer123!', 'Liam', 'Customer', 'CUSTOMER', true, CURRENT_TIMESTAMP);

INSERT INTO seller_profile (id, user_id, shop_name, description, logo_url, rating) VALUES
(1, 2, 'Ava Luxury Store', 'Curated premium products for modern lifestyle.', 'https://images.unsplash.com/photo-1441986300917-64674bd600d8', 4.8);

INSERT INTO address (id, user_id, street, city, postal_code, country, principal) VALUES
(1, 3, '12 Habib Bourguiba', 'Tunis', '1000', 'Tunisia', true),
(2, 3, '22 Carthage Road', 'Tunis', '1054', 'Tunisia', false);

INSERT INTO category (id, name, description, parent_id) VALUES
(1, 'Luxury Fashion', 'Premium designer fashion products', null),
(2, 'Smart Tech', 'High-end consumer electronics', null),
(3, 'Home Decor', 'Modern luxury home selections', null),
(4, 'Men Fashion', 'Subcategory for men fashion', 1);

INSERT INTO coupon (id, code, type, value, min_order_amount, expires_at, max_usages, current_usages, active) VALUES
(1, 'WELCOME10', 'PERCENT', 10, 100, '2030-12-31 23:59:59', 500, 0, true),
(2, 'PREMIUM50', 'FIXED', 50, 300, '2030-12-31 23:59:59', 200, 0, true);

INSERT INTO product (id, seller_id, name, description, price, promo_price, active, stock, sales_count, created_at) VALUES
(1, 2, 'Silk Signature Blazer', 'Tailored blazer with artisan silk blend fabric.', 349.99, 299.99, true, 25, 0, CURRENT_TIMESTAMP),
(2, 2, 'Aurora Pro Headphones', 'Noise-cancelling wireless headphones with hi-res sound.', 399.00, null, true, 40, 0, CURRENT_TIMESTAMP),
(3, 2, 'Marble Accent Lamp', 'Minimalist brass lamp with marble base.', 179.00, 149.00, true, 18, 0, CURRENT_TIMESTAMP);

INSERT INTO product_categories (product_id, category_id) VALUES
(1, 1),
(1, 4),
(2, 2),
(3, 3);

INSERT INTO product_image (id, product_id, image_url, primary_image) VALUES
(1, 1, 'https://images.unsplash.com/photo-1441986300917-64674bd600d8', true),
(2, 2, 'https://images.unsplash.com/photo-1587825140708-dfaf72ae4b04', true),
(3, 3, 'https://images.unsplash.com/photo-1618220179428-22790b461013', true);

INSERT INTO product_variant (id, product_id, attribute_name, attribute_value, price_delta, stock) VALUES
(1, 1, 'Size', 'M', 0, 10),
(2, 1, 'Size', 'L', 10, 8),
(3, 2, 'Color', 'Black', 0, 25);
