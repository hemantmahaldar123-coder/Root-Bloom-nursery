-- Root & Bloom Nursery - Seed Data
USE plant_nursery_db;

-- Application Settings
INSERT INTO app_settings (setting_key, setting_value) VALUES
('low_stock_threshold', '8');

-- Admins (Default password for demo: admin123)
INSERT INTO admins (name, email, password_hash) VALUES
('Aarav Sharma (Head Horticulturist)', 'admin@rootandbloom.com', 'a1b2c3d4e5f60718:9879a6c081970a685052bdaf0cba84347009c2f6f758c7a05257f5dcd6485ca8');

-- Customers (Default password for demo: customer123)
INSERT INTO customers (name, email, phone, password_hash, address, city, pincode) VALUES
('Ananya Verma', 'ananya@example.com', '9876543210', 'f1e2d3c4b5a69788:331278735692057e38c4bdc36ec779fcb0dd77ae91c4d8e0acef1c50edb5f9c7', '42 Indiranagar 2nd Stage', 'Bengaluru', '560038'),
('Rohan Kulkarni', 'rohan@example.com', '9823456789', 'f1e2d3c4b5a69788:331278735692057e38c4bdc36ec779fcb0dd77ae91c4d8e0acef1c50edb5f9c7', '18 Koregaon Park Lane 4', 'Pune', '411001'),
('Meera Nair', 'meera@example.com', '9845123456', 'f1e2d3c4b5a69788:331278735692057e38c4bdc36ec779fcb0dd77ae91c4d8e0acef1c50edb5f9c7', '7B Marine Drive Apartments', 'Kochi', '682031'),
('Vikramaditya Rao', 'vikram@example.com', '9911223344', 'f1e2d3c4b5a69788:331278735692057e38c4bdc36ec779fcb0dd77ae91c4d8e0acef1c50edb5f9c7', '104 Banjara Hills Road 12', 'Hyderabad', '500034'),
('Priya Deshmukh', 'priya@example.com', '9765432109', 'f1e2d3c4b5a69788:331278735692057e38c4bdc36ec779fcb0dd77ae91c4d8e0acef1c50edb5f9c7', '25 Shivaji Park West', 'Mumbai', '400028');

-- Categories (8 categories)
INSERT INTO categories (category_name, description) VALUES
('Indoor Plants', 'Lush foliage varieties curated to thrive inside sunlit living rooms and workspaces.'),
('Flowering Plants', 'Vibrant seasonal and perennial blooms for balconies, patios, and garden beds.'),
('Low-light Plants', 'Resilient greenery adapted for shaded corners, hallways, and north-facing rooms.'),
('Succulents', 'Architectural, drought-tolerant desert beauties with minimal watering needs.'),
('Medicinal Plants', 'Traditional Ayurvedic and culinary herbs prized for wellness and natural remedies.'),
('Outdoor Plants', 'Hardy landscape shrubs, palms, and climbers built for open sunlight and fresh air.'),
('Fruit Plants', 'Grafted dwarf and patio fruiting saplings ready for home orchards and terraces.'),
('Air Purifying Plants', 'NASA-studied botanical purifiers that naturally refresh indoor air quality.');

-- Plants (22 plants)
INSERT INTO plants (category_id, name, description, price, stock_quantity, image_path, watering_requirements, sunlight_requirements, soil_requirements, care_instructions, is_active) VALUES
(1, 'Snake Plant', 'Architectural upright sword-shaped leaves with golden edges. Virtually indestructible and ideal for bedrooms.', 299.00, 32, '/images/prod-snake.jpg', 'Every 10-14 days; allow soil to dry completely', 'Low to bright indirect light', 'Well-draining cactus or succulent mix', 'Avoid overwatering in winter. Wipe dust from leaves monthly with a damp cloth.', TRUE),
(8, 'Peace Lily', 'Elegant glossy dark leaves topped with serene white spathe blooms. Exceptional natural indoor air purifier.', 349.00, 24, '/images/prod-peace-lily.jpg', 'Twice a week; keep soil lightly moist', 'Medium indirect light; tolerates shade', 'Rich, loose peat-based potting mix', 'Mist leaves occasionally. Leaves droop slightly when thirsty and perk up quickly after watering.', TRUE),
(4, 'Jade Plant', 'Beloved lucky succulent with thick, glossy oval leaves on sturdy woody stems. Easy to shape as a tabletop bonsai.', 199.00, 40, '/images/prod-jade.jpg', 'Every 7-10 days when top 2 inches are dry', 'Bright indirect to gentle morning sun', 'Sandy, fast-draining succulent soil', 'Ensure pot has drainage holes. Rotate pot weekly for balanced growth.', TRUE),
(1, 'Money Plant', 'Trailing heart-shaped variegated foliage that brings lush cascading green energy to shelves and hanging planters.', 249.00, 45, '/images/prod-money.jpg', 'Once a week; when top inch feels dry', 'Bright to medium indirect light', 'Well-draining coco-peat and compost mix', 'Trim leggy vines to encourage bushier growth. Can also root easily in water.', TRUE),
(1, 'Monstera Deliciosa', 'Iconic Swiss Cheese Plant with dramatic fenestrated tropical leaves that make a bold living-room statement.', 599.00, 14, '/images/cat-indoor.jpg', 'Every 5-7 days when top 2 inches dry', 'Bright indirect filtered sunlight', 'Chunky aroid mix with bark and perlite', 'Provide a moss pole for climbing support. Wipe leaves to maximize photosynthesis.', TRUE),
(2, 'Hibiscus', 'Tropical flowering shrub producing large, vibrant coral-pink blossoms almost year-round in warm sunshine.', 279.00, 18, '/images/cat-flowering.jpg', '3-4 times a week in summer', 'Full direct sun (5-6 hours daily)', 'Fertile, slightly acidic loamy soil', 'Deadhead spent blooms and feed with organic potassium-rich fertilizer biweekly.', TRUE),
(5, 'Aloe Vera', 'Soothing medicinal succulent filled with cooling nutrient-rich gel. A must-have kitchen windowsill companion.', 189.00, 36, '/images/prod-aloe-vera.jpg', 'Every 12-15 days sparingly', 'Bright indirect or gentle morning sun', 'Gritty, well-draining sandy mix', 'Never let water sit in the rosette. Harvest outer mature leaves as needed.', TRUE),
(5, 'Tulsi (Holy Basil)', 'Sacred aromatic Indian herb revered for immunity-boosting teas and soothing wellness properties.', 149.00, 50, '/images/cat-medicinal.jpg', 'Daily light watering; keep moist', '4-6 hours of direct morning sunlight', 'Fertile garden loam with vermicompost', 'Pinch flower spikes early to promote lush bushy leaf growth.', TRUE),
(6, 'Areca Palm', 'Feathery, arching golden-green fronds that add tropical resort elegance and natural humidity to spacious rooms.', 499.00, 12, '/images/prod-areca-palm.jpg', '2-3 times a week; keep evenly moist', 'Bright filtered light or partial sun', 'Loamy, well-draining palm mix', 'Avoid harsh afternoon sun which can scorch tips. Mist fronds in dry weather.', TRUE),
(3, 'ZZ Plant', 'Glossy emerald-green leaflets on sculptural stems. Thrives in low-light offices and requires minimal attention.', 399.00, 22, '/images/cat-lowlight.jpg', 'Every 2-3 weeks; drought tolerant', 'Low to bright indirect light', 'Fast-draining aerated potting mix', 'Stores water in underground rhizomes; err on the side of underwatering.', TRUE),
(1, 'Rubber Plant (Burgundy)', 'Deep wine-tinted, leathery glossy leaves that bring rich architectural contrast to minimalist interiors.', 449.00, 6, '/images/prod-rubber-plant.jpg', 'Every 7-10 days when top soil dries', 'Bright indirect light', 'Well-draining indoor potting mix', 'Wipe broad leaves gently with a soft damp cloth for a natural sheen.', TRUE),
(3, 'Boston Fern', 'Lush, cascading ruffly fronds that thrive in humid bathrooms and shaded balconies.', 269.00, 15, '/images/prod-boston-fern.jpg', 'Keep soil consistently moist, not soggy', 'Indirect or dappled shade', 'Peat-rich moisture-retentive mix', 'Mist daily or place on a pebble humidity tray.', TRUE),
(8, 'Spider Plant', 'Arching variegated ribbon foliage with charming baby plantlets. Safe for pets and great for hanging baskets.', 179.00, 28, '/images/prod-spider-plant.jpg', 'Once or twice a week', 'Bright to medium indirect light', 'Light, well-draining all-purpose mix', 'Use filtered or rainwater if leaf tips brown due to tap water minerals.', TRUE),
(4, 'Echeveria Elegans', 'Symmetrical powdery-blue rosette succulent ideal for sunny desks, terrariums, and ceramic planters.', 159.00, 30, '/images/cat-succulents.jpg', 'Every 10-14 days at soil base', 'Bright direct or strong indirect sun', 'Cactus & succulent gritty mix', 'Water at the soil line rather than over the rosette to prevent rot.', TRUE),
(2, 'English Lavender', 'Fragrant purple flower spikes with calming aroma and silvery-green foliage.', 329.00, 5, '/images/prod-lavender.jpg', 'Twice a week; prefers drier roots', 'Full sun (6+ hours daily)', 'Alkaline, sandy, fast-draining soil', 'Prune lightly after flowering to maintain compact shape.', TRUE),
(2, 'Miniature Rose Bush', 'Compact potted rose bursting with velvety blooms for sunny balconies and window boxes.', 259.00, 19, '/images/prod-rose.jpg', 'Every 2-3 days in morning', 'Full direct sunlight', 'Rich compost-amended rose mix', 'Prune faded flowers regularly and apply neem oil monthly.', TRUE),
(6, 'Mogra (Arabian Jasmine)', 'Intensely fragrant star-white blooms cherished for evening garden scent and traditional garlands.', 229.00, 21, '/images/prod-jasmine.jpg', 'Every 2 days in warm weather', 'Full sun to light afternoon shade', 'Well-draining fertile loam', 'Prune lightly in late winter to trigger abundant spring buds.', TRUE),
(7, 'Kagzi Lemon Sapling', 'Grafted dwarf citrus tree yielding fragrant blossoms and juicy aromatic lemons in large patio pots.', 459.00, 7, '/images/prod-lemon.jpg', 'Deep watering 2-3 times a week', '6-8 hours of full sunlight', 'Slightly acidic, well-draining loam', 'Feed with citrus micronutrient fertilizer every 4-6 weeks.', TRUE),
(7, 'Dwarf Guava Sapling', 'Compact fruiting variety suited for terrace containers, producing sweet pink-fleshed guavas.', 389.00, 11, '/images/prod-guava.jpg', 'Every 2-3 days', 'Full outdoor sunlight', 'Deep, fertile, well-draining soil', 'Support young branches and prune after harvest season.', TRUE),
(5, 'Curry Leaf (Kadi Patta)', 'Essential culinary herb tree with aromatic glossy leaflets prized in Indian kitchens.', 169.00, 0, '/images/prod-curry-leaf.jpg', '2-3 times a week', 'Bright sunlight (4-6 hours)', 'Well-draining loamy soil', 'Pinch top growing tip to encourage side branching.', TRUE),
(5, 'Fresh Rosemary', 'Woody Mediterranean culinary herb with pine-scented needle leaves and delicate blue blooms.', 219.00, 16, '/images/prod-rosemary.jpg', 'When top 2 inches of soil are dry', 'Full sun (6 hours daily)', 'Sandy, fast-draining herb mix', 'Never let roots sit in water; thrives with good air circulation.', TRUE),
(4, 'Haworthia Zebra', 'Compact dark-green succulent striped with striking white pearlescent bands. Perfect for office desks.', 189.00, 4, '/images/prod-haworthia.jpg', 'Every 14 days', 'Bright indirect light', 'Coarse succulent & perlite mix', 'Low maintenance; ideal starter succulent for indoor spaces.', TRUE);

-- Sample Orders
INSERT INTO orders (customer_id, order_date, total_amount, delivery_address, city, pincode, contact_number, payment_method, payment_status, order_status, order_notes) VALUES
(1, DATE_SUB(NOW(), INTERVAL 45 DAY), 847.00, '42 Indiranagar 2nd Stage', 'Bengaluru', '560038', '9876543210', 'Online Payment - Demo Mode', 'Paid', 'Delivered', 'Please ring the bell twice.'),
(2, DATE_SUB(NOW(), INTERVAL 32 DAY), 698.00, '18 Koregaon Park Lane 4', 'Pune', '411001', '9823456789', 'Cash on Delivery', 'Paid', 'Delivered', 'Leave with security if unavailable.'),
(3, DATE_SUB(NOW(), INTERVAL 18 DAY), 798.00, '7B Marine Drive Apartments', 'Kochi', '682031', '9845123456', 'Online Payment - Demo Mode', 'Paid', 'Delivered', NULL),
(4, DATE_SUB(NOW(), INTERVAL 10 DAY), 548.00, '104 Banjara Hills Road 12', 'Hyderabad', '500034', '9911223344', 'Online Payment - Demo Mode', 'Paid', 'Shipped', 'Handle with care.'),
(5, DATE_SUB(NOW(), INTERVAL 5 DAY), 448.00, '25 Shivaji Park West', 'Mumbai', '400028', '9765432109', 'Cash on Delivery', 'Pending', 'Packed', NULL),
(1, DATE_SUB(NOW(), INTERVAL 2 DAY), 599.00, '42 Indiranagar 2nd Stage', 'Bengaluru', '560038', '9876543210', 'Online Payment - Demo Mode', 'Paid', 'Confirmed', 'Gift wrap if possible.'),
(2, DATE_SUB(NOW(), INTERVAL 1 DAY), 299.00, '18 Koregaon Park Lane 4', 'Pune', '411001', '9823456789', 'Cash on Delivery', 'Pending', 'Placed', NULL),
(3, DATE_SUB(NOW(), INTERVAL 25 DAY), 349.00, '7B Marine Drive Apartments', 'Kochi', '682031', '9845123456', 'Online Payment - Demo Mode', 'Refunded', 'Cancelled', 'Changed delivery address.');

-- Sample Order Items
INSERT INTO order_items (order_id, plant_id, quantity, unit_price, subtotal) VALUES
(1, 1, 2, 299.00, 598.00),
(1, 4, 1, 249.00, 249.00),
(2, 2, 2, 349.00, 698.00),
(3, 5, 1, 599.00, 599.00),
(3, 3, 1, 199.00, 199.00),
(4, 1, 1, 299.00, 299.00),
(4, 4, 1, 249.00, 249.00),
(5, 3, 1, 199.00, 199.00),
(5, 4, 1, 249.00, 249.00),
(6, 5, 1, 599.00, 599.00),
(7, 1, 1, 299.00, 299.00),
(8, 2, 1, 349.00, 349.00);

-- Sample Payments
INSERT INTO payments (order_id, payment_method, amount, payment_status, transaction_reference, payment_date) VALUES
(1, 'Online Payment - Demo Mode', 847.00, 'Paid', 'RB-DEMO-90142', DATE_SUB(NOW(), INTERVAL 45 DAY)),
(2, 'Cash on Delivery', 698.00, 'Paid', 'COD-COLLECTED-204', DATE_SUB(NOW(), INTERVAL 30 DAY)),
(3, 'Online Payment - Demo Mode', 798.00, 'Paid', 'RB-DEMO-90418', DATE_SUB(NOW(), INTERVAL 18 DAY)),
(4, 'Online Payment - Demo Mode', 548.00, 'Paid', 'RB-DEMO-90811', DATE_SUB(NOW(), INTERVAL 10 DAY)),
(5, 'Cash on Delivery', 448.00, 'Pending', 'COD-PENDING-501', DATE_SUB(NOW(), INTERVAL 5 DAY)),
(6, 'Online Payment - Demo Mode', 599.00, 'Paid', 'RB-DEMO-91203', DATE_SUB(NOW(), INTERVAL 2 DAY)),
(7, 'Cash on Delivery', 299.00, 'Pending', 'COD-PENDING-701', DATE_SUB(NOW(), INTERVAL 1 DAY)),
(8, 'Online Payment - Demo Mode', 349.00, 'Refunded', 'RB-DEMO-90305', DATE_SUB(NOW(), INTERVAL 25 DAY));

-- Sample Reviews (matching delivered orders)
INSERT INTO reviews (customer_id, plant_id, order_id, rating, review_text) VALUES
(1, 1, 1, 5, 'Arrived in sturdy eco-friendly packaging! Vibrant upright leaves and zero soil spill.'),
(1, 4, 1, 5, 'The Money Plant is super lush and already growing new trailing shoots.'),
(2, 2, 2, 5, 'Healthy Peace Lily with two fresh white blooms. Brightened up my study immediately.'),
(3, 5, 3, 5, 'Stunning Monstera with gorgeous fenestrations. Worth every rupee!'),
(3, 3, 3, 4, 'Cute terracotta-ready Jade Plant, very healthy stem and thick leaves.');

-- Initial Stock Logs
INSERT INTO stock_logs (plant_id, previous_quantity, new_quantity, change_reason, updated_by) VALUES
(1, 35, 32, 'Initial nursery allocation & sample orders', 'System Seed'),
(11, 10, 6, 'Seasonal showroom display allocation', 'admin@rootandbloom.com'),
(20, 5, 0, 'Sold out - awaiting fresh batch', 'admin@rootandbloom.com');
