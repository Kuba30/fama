-- 1. Users
CREATE TABLE users (
                       id BIGSERIAL PRIMARY KEY,
                       name VARCHAR(255) NOT NULL,
                       email VARCHAR(255) NOT NULL UNIQUE,
                       password VARCHAR(255) NOT NULL,
                       role VARCHAR(10) DEFAULT 'USER' CHECK (role IN ('USER', 'ADMIN')),
                       address TEXT,
                       created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 2. Categories
CREATE TABLE categories (
                            id SERIAL PRIMARY KEY,
                            name VARCHAR(255) NOT NULL UNIQUE
);

-- 3. Products
CREATE TABLE products (
                          id BIGSERIAL PRIMARY KEY,
                          name VARCHAR(255) NOT NULL,
                          price DECIMAL(10,2) NOT NULL,
                          description TEXT NOT NULL,
                          stock INT NOT NULL DEFAULT 0,
                          category_id INT REFERENCES categories(id) ON DELETE SET NULL,
                          created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 4. Orders
CREATE TABLE orders (
                        id BIGSERIAL PRIMARY KEY,
                        user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
                        status VARCHAR(20) NOT NULL DEFAULT 'PENDING'
                            CHECK (status IN ('PENDING', 'CONFIRMED', 'SHIPPED', 'DELIVERED', 'CANCELLED')),
                        total_price DECIMAL(10,2) NOT NULL,
                        shipping_address TEXT NOT NULL,
                        created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 5. Order items
CREATE TABLE order_items (
                             id BIGSERIAL PRIMARY KEY,
                             order_id BIGINT NOT NULL REFERENCES orders(id) ON DELETE CASCADE,
                             product_id BIGINT NOT NULL REFERENCES products(id) ON DELETE CASCADE,
                             quantity INT NOT NULL CHECK (quantity > 0),
                             unit_price DECIMAL(10,2) NOT NULL
);

-- 6. Refresh tokens
CREATE TABLE refresh_token (
                               id BIGSERIAL PRIMARY KEY,
                               token TEXT NOT NULL UNIQUE,
                               user_id BIGINT NOT NULL,
                               expires_at TIMESTAMP NOT NULL,
                               created TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                               CONSTRAINT fk_refresh_token_user
                                   FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- =====================
-- SEED DATA
-- =====================

-- Categories
INSERT INTO categories (name) VALUES
                                  ('Antibiotics'),
                                  ('Pain Relief'),
                                  ('Vitamins & Supplements'),
                                  ('Cardiovascular'),
                                  ('Digestive Health'),
                                  ('Respiratory'),
                                  ('Skin Care'),
                                  ('Diabetes'),
                                  ('Mental Health'),
                                  ('Eye & Ear Care');

-- Admin user (password: admin123 - bcrypt hashed)
INSERT INTO users (name, email, password, role, address) VALUES
    ('Admin', 'admin@fama.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'ADMIN', 'Admin HQ');



INSERT INTO products (name, price, description, stock, category_id) VALUES
-- Antibiotics (category_id = 1)
('Amoxicillin 500mg', 15.99, 'Broad-spectrum antibiotic for bacterial infections', 120, 1),
('Ciprofloxacin 250mg', 22.50, 'Antibiotic for urinary tract and respiratory infections', 85, 1),
('Azithromycin 250mg', 18.75, 'Macrolide antibiotic for respiratory and skin infections', 95, 1),
('Doxycycline 100mg', 20.00, 'Tetracycline antibiotic for acne and respiratory infections', 70, 1),
('Metronidazole 400mg', 12.30, 'Antibiotic for anaerobic bacterial infections', 60, 1),

-- Pain Relief (category_id = 2)
('Paracetamol 500mg', 5.99, 'Pain reliever and fever reducer for mild to moderate pain', 200, 2),
('Ibuprofen 400mg', 7.50, 'NSAID for pain relief and inflammation', 180, 2),
('Aspirin 300mg', 4.50, 'Pain reliever and blood thinner for cardiovascular health', 150, 2),
('Naproxen 250mg', 9.99, 'NSAID for arthritis and muscle pain', 100, 2),
('Diclofenac 50mg', 8.75, 'NSAID for joint pain and inflammation', 90, 2),

-- Vitamins & Supplements (category_id = 3)
('Vitamin C 1000mg', 12.99, 'Immune system support and antioxidant', 250, 3),
('Vitamin D3 2000IU', 14.50, 'Bone health and immune function support', 200, 3),
('Omega-3 Fish Oil', 24.99, 'Heart health and brain function support', 80, 3),
('Multivitamin Complex', 19.99, 'Daily multivitamin with minerals for overall health', 150, 3),
('Zinc 50mg', 9.99, 'Immune support and wound healing', 120, 3),

-- Cardiovascular (category_id = 4)
('Atorvastatin 20mg', 35.00, 'Statin for cholesterol management', 65, 4),
('Lisinopril 10mg', 28.50, 'ACE inhibitor for high blood pressure', 75, 4),
('Amlodipine 5mg', 32.00, 'Calcium channel blocker for hypertension', 70, 4),
('Metoprolol 50mg', 30.00, 'Beta-blocker for high blood pressure and heart rate', 60, 4),
('Clopidogrel 75mg', 40.00, 'Antiplatelet agent for heart attack prevention', 55, 4),

-- Digestive Health (category_id = 5)
('Omeprazole 20mg', 16.50, 'Proton pump inhibitor for acid reflux and GERD', 110, 5),
('Ranitidine 150mg', 14.00, 'H2 blocker for heartburn and ulcers', 90, 5),
('Loperamide 2mg', 8.99, 'Antidiarrheal medication for acute diarrhea', 130, 5),
('Domperidone 10mg', 18.00, 'Antiemetic for nausea and vomiting', 80, 5),
('Simethicone 125mg', 6.50, 'Anti-gas medication for bloating and gas', 200, 5),

-- Respiratory (category_id = 6)
('Salbutamol Inhaler', 45.00, 'Bronchodilator for asthma and COPD', 45, 6),
('Cetirizine 10mg', 11.50, 'Antihistamine for allergies and hay fever', 160, 6),
('Fexofenadine 120mg', 18.00, 'Non-drowsy antihistamine for seasonal allergies', 100, 6),
('Budesonide Inhaler', 55.00, 'Corticosteroid for asthma maintenance', 30, 6),
('Montelukast 10mg', 25.00, 'Leukotriene receptor antagonist for asthma', 70, 6),

-- Skin Care (category_id = 7)
('Hydrocortisone Cream 1%', 12.99, 'Topical corticosteroid for skin inflammation', 140, 7),
('Clotrimazole Cream', 14.50, 'Antifungal cream for skin infections', 110, 7),
('Retinol Cream 0.05%', 29.99, 'Vitamin A derivative for acne and anti-aging', 85, 7),
('Benzoyl Peroxide 5%', 16.50, 'Topical treatment for acne', 95, 7),
('Salicylic Acid 2%', 13.99, 'Kerolytic agent for acne and skin exfoliation', 100, 7),

-- Diabetes (category_id = 8)
('Metformin 500mg', 22.00, 'Biguanide for type 2 diabetes management', 90, 8),
('Glimepiride 2mg', 28.50, 'Sulfonylurea for type 2 diabetes', 75, 8),
('Sitagliptin 100mg', 65.00, 'DPP-4 inhibitor for type 2 diabetes', 50, 8),
('Insulin Glargine', 120.00, 'Long-acting insulin for diabetes', 40, 8),
('Empagliflozin 10mg', 75.00, 'SGLT2 inhibitor for type 2 diabetes', 45, 8),

-- Mental Health (category_id = 9)
('Sertraline 50mg', 38.00, 'SSRI for depression and anxiety', 70, 9),
('Escitalopram 10mg', 40.00, 'SSRI for depression and generalized anxiety', 65, 9),
('Alprazolam 0.5mg', 25.00, 'Benzodiazepine for anxiety and panic disorders', 55, 9),
('Diazepam 5mg', 22.00, 'Benzodiazepine for anxiety and muscle spasms', 60, 9),
('Fluoxetine 20mg', 35.00, 'SSRI for depression and OCD', 75, 9),

-- Eye & Ear Care (category_id = 10)
('Ciprofloxacin Eye Drops', 28.00, 'Antibiotic eye drops for bacterial conjunctivitis', 80, 10),
('Olopatadine Eye Drops', 32.50, 'Antihistamine eye drops for allergic conjunctivitis', 70, 10),
('Ciprofloxacin Ear Drops', 30.00, 'Antibiotic ear drops for otitis externa', 65, 10),
('Dexamethasone Eye Drops', 35.00, 'Corticosteroid eye drops for inflammation', 55, 10),
('Sodium Chloride Ear Drops', 12.50, 'Ear wax softening drops', 120, 10);