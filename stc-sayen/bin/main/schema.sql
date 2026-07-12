CREATE TABLE documents (
   id BIGINT AUTO_INCREMENT PRIMARY KEY,
   transaction_id VARCHAR(50) NOT NULL,
   request_id VARCHAR(50) NOT NULL,
   email VARCHAR(255) NOT NULL,
   first_name VARCHAR(255) NOT NULL,
   last_name VARCHAR(255) NOT NULL,
   stamp_page_number INT NOT NULL,
   stamp_lower_left_x FLOAT NOT NULL,
   stamp_lower_left_y FLOAT NOT NULL,
   stamp_upper_right_x FLOAT NOT NULL,
   stamp_upper_right_y FLOAT NOT NULL,
   stamp_image_base64 BLOB NULL,
   original_doc_bytes BLOB NULL,
   signed_doc_bytes BLOB NULL,
   final_doc_bytes BLOB NULL,
   created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
   updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);
CREATE INDEX idx_request_id ON documents (request_id);
CREATE INDEX idx_transaction_id ON documents (transaction_id);
