CREATE TABLE categories (
                            id NUMBER PRIMARY KEY,
                            name VARCHAR2(80) NOT NULL UNIQUE,
                            description VARCHAR2(255),
                            image_url VARCHAR2(500)
);

CREATE SEQUENCE categories_seq START WITH 1 INCREMENT BY 1;
CREATE OR REPLACE TRIGGER categories_bir BEFORE INSERT ON categories FOR EACH ROW
BEGIN SELECT categories_seq.NEXTVAL INTO :new.id FROM dual; END;
/

CREATE TABLE products (
                          id NUMBER PRIMARY KEY,
                          category_id NUMBER NOT NULL,
                          name VARCHAR2(120) NOT NULL,
                          unit VARCHAR2(30) NOT NULL,
                          base_price NUMBER(10, 2) NOT NULL,
                          image_url VARCHAR2(500),
                          is_available NUMBER(1) DEFAULT 1 NOT NULL,
                          CONSTRAINT fk_product_category FOREIGN KEY (category_id) REFERENCES categories(id)
);

CREATE SEQUENCE products_seq START WITH 1 INCREMENT BY 1;
CREATE OR REPLACE TRIGGER products_bir BEFORE INSERT ON products FOR EACH ROW
BEGIN SELECT products_seq.NEXTVAL INTO :new.id FROM dual; END;
/

CREATE TABLE offers (
                        id NUMBER PRIMARY KEY,
                        product_id NUMBER NULL,
                        promo_code VARCHAR2(40) UNIQUE,
                        discount_percent NUMBER(5, 2) NOT NULL,
                        valid_from TIMESTAMP NOT NULL,
                        valid_until TIMESTAMP NOT NULL,
                        is_active NUMBER(1) DEFAULT 1 NOT NULL,
                        CONSTRAINT fk_offer_product FOREIGN KEY (product_id) REFERENCES products(id)
);

CREATE SEQUENCE offers_seq START WITH 1 INCREMENT BY 1;
CREATE OR REPLACE TRIGGER offers_bir BEFORE INSERT ON offers FOR EACH ROW
BEGIN SELECT offers_seq.NEXTVAL INTO :new.id FROM dual; END;
/

CREATE TABLE feedback (
                          id NUMBER PRIMARY KEY,
                          user_id NUMBER NOT NULL,
                          product_id NUMBER NULL,
                          rating NUMBER(1) CHECK (rating BETWEEN 1 AND 5),
                          comments VARCHAR2(1000),
                          created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                          CONSTRAINT fk_feedback_product FOREIGN KEY (product_id) REFERENCES products(id)
);

CREATE SEQUENCE feedback_seq START WITH 1 INCREMENT BY 1;
CREATE OR REPLACE TRIGGER feedback_bir BEFORE INSERT ON feedback FOR EACH ROW
BEGIN SELECT feedback_seq.NEXTVAL INTO :new.id FROM dual; END;
/

-- Seed the 7 Categories
INSERT INTO categories (name, description) VALUES ('Fruits', 'Fresh seasonal and exotic fruits');
INSERT INTO categories (name, description) VALUES ('Vegetables', 'Farm-fresh daily vegetables');
INSERT INTO categories (name, description) VALUES ('Food', 'Packaged staples, grains, spices, and snacks');
INSERT INTO categories (name, description) VALUES ('Non-Food', 'Household cleaning, personal care, and essentials');
INSERT INTO categories (name, description) VALUES ('GM', 'General Merchandise, kitchenware, and daily utility');
INSERT INTO categories (name, description) VALUES ('Poultry', 'Fresh chicken, eggs, and chilled poultry products');
INSERT INTO categories (name, description) VALUES ('Dairy & Bakery', 'Milk, curd, butter, bread, and fresh bakes');
COMMIT;