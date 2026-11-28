-- Existing products remain visible in the full catalog until classified by an admin.
ALTER TABLE tb_product ADD COLUMN category VARCHAR(32) NOT NULL DEFAULT 'UNCATEGORIZED';
ALTER TABLE tb_product ALTER COLUMN category DROP DEFAULT;

ALTER TABLE tb_product ADD CONSTRAINT ck_product_category
    CHECK (category IN ('UNCATEGORIZED', 'HARDWARE', 'GRAPHICS_CARDS', 'PERIPHERALS', 'MONITORS', 'GAMING'));
CREATE INDEX idx_product_category ON tb_product (category);
