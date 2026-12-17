-- TenderNova Procurement Portal - schema
-- MySQL 5.7+ / MariaDB 10.4+
DROP DATABASE IF EXISTS tendernova;
CREATE DATABASE tendernova CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE tendernova;

CREATE TABLE users (
  id            BIGINT AUTO_INCREMENT PRIMARY KEY,
  email         VARCHAR(160) NOT NULL UNIQUE,
  password_hash VARCHAR(255) NOT NULL,
  full_name     VARCHAR(120) NOT NULL,
  role          VARCHAR(20)  NOT NULL,
  status        VARCHAR(20)  NOT NULL DEFAULT 'ACTIVE',
  created_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE suppliers (
  user_id      BIGINT PRIMARY KEY,
  company_name VARCHAR(160) NOT NULL,
  reg_no       VARCHAR(60),
  tax_id       VARCHAR(60),
  categories   VARCHAR(255),
  phone        VARCHAR(30),
  address      VARCHAR(255),
  blacklisted  TINYINT(1) NOT NULL DEFAULT 0,
  CONSTRAINT fk_sup_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE evaluators (
  user_id    BIGINT PRIMARY KEY,
  expertise  VARCHAR(160),
  department VARCHAR(120),
  CONSTRAINT fk_eval_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE administrators (
  user_id     BIGINT PRIMARY KEY,
  designation VARCHAR(120),
  CONSTRAINT fk_admin_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE schedulers (
  user_id      BIGINT PRIMARY KEY,
  service_name VARCHAR(120),
  CONSTRAINT fk_sched_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE empanelments (
  id          BIGINT AUTO_INCREMENT PRIMARY KEY,
  supplier_id BIGINT NOT NULL,
  status      VARCHAR(20) NOT NULL,
  applied_at  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  reviewed_by BIGINT NULL,
  reviewed_at DATETIME NULL,
  valid_until DATE NULL,
  remarks     VARCHAR(400),
  UNIQUE KEY uq_emp_supplier (supplier_id),
  CONSTRAINT fk_emp_sup FOREIGN KEY (supplier_id) REFERENCES suppliers(user_id) ON DELETE CASCADE,
  CONSTRAINT fk_emp_rev FOREIGN KEY (reviewed_by) REFERENCES users(id) ON DELETE SET NULL
) ENGINE=InnoDB;

CREATE TABLE tenders (
  id                BIGINT AUTO_INCREMENT PRIMARY KEY,
  ref_no            VARCHAR(40) NOT NULL UNIQUE,
  title             VARCHAR(200) NOT NULL,
  description       TEXT,
  category          VARCHAR(80) NOT NULL,
  estimated_value   DECIMAL(15,2) NOT NULL DEFAULT 0,
  min_bid_value     DECIMAL(15,2) NULL,
  max_bid_value     DECIMAL(15,2) NULL,
  location          VARCHAR(160),
  publish_date      DATETIME NULL,
  deadline          DATETIME NOT NULL,
  opening_date      DATETIME NULL,
  status            VARCHAR(30) NOT NULL DEFAULT 'DRAFT',
  evaluation_method VARCHAR(30) NOT NULL DEFAULT 'QCBS',
  created_by        BIGINT NOT NULL,
  created_at        DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_tender_admin FOREIGN KEY (created_by) REFERENCES users(id),
  KEY idx_tender_status (status),
  KEY idx_tender_deadline (deadline)
) ENGINE=InnoDB;

CREATE TABLE tender_documents (
  id          BIGINT AUTO_INCREMENT PRIMARY KEY,
  tender_id   BIGINT NOT NULL,
  file_name   VARCHAR(255) NOT NULL,
  stored_name VARCHAR(255) NOT NULL,
  mime_type   VARCHAR(120),
  size_bytes  BIGINT DEFAULT 0,
  version     INT NOT NULL DEFAULT 1,
  uploaded_by BIGINT NOT NULL,
  uploaded_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_doc_tender FOREIGN KEY (tender_id) REFERENCES tenders(id) ON DELETE CASCADE,
  CONSTRAINT fk_doc_user FOREIGN KEY (uploaded_by) REFERENCES users(id)
) ENGINE=InnoDB;

CREATE TABLE eligibility_criteria (
  id          BIGINT AUTO_INCREMENT PRIMARY KEY,
  tender_id   BIGINT NOT NULL,
  code        VARCHAR(40) NOT NULL,
  description VARCHAR(300) NOT NULL,
  mandatory   TINYINT(1) NOT NULL DEFAULT 1,
  min_value   DECIMAL(15,2) NULL,
  max_value   DECIMAL(15,2) NULL,
  CONSTRAINT fk_elc_tender FOREIGN KEY (tender_id) REFERENCES tenders(id) ON DELETE CASCADE,
  UNIQUE KEY uq_elc (tender_id, code)
) ENGINE=InnoDB;

CREATE TABLE evaluation_criteria (
  id         BIGINT AUTO_INCREMENT PRIMARY KEY,
  tender_id  BIGINT NOT NULL,
  code       VARCHAR(40) NOT NULL,
  name       VARCHAR(160) NOT NULL,
  weight_pct INT NOT NULL,
  max_score  INT NOT NULL DEFAULT 100,
  CONSTRAINT fk_evc_tender FOREIGN KEY (tender_id) REFERENCES tenders(id) ON DELETE CASCADE,
  UNIQUE KEY uq_evc (tender_id, code)
) ENGINE=InnoDB;

CREATE TABLE bids (
  id               BIGINT AUTO_INCREMENT PRIMARY KEY,
  ref_no           VARCHAR(40) NOT NULL UNIQUE,
  tender_id        BIGINT NOT NULL,
  supplier_id      BIGINT NOT NULL,
  submitted_at     DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  status           VARCHAR(30) NOT NULL DEFAULT 'SUBMITTED',
  sealed_amount    DECIMAL(15,2) NOT NULL,
  is_sealed        TINYINT(1) NOT NULL DEFAULT 1,
  current_revision INT NOT NULL DEFAULT 1,
  submission_hash  VARCHAR(128) NOT NULL,
  withdrawal_reason VARCHAR(300),
  UNIQUE KEY uq_bid (tender_id, supplier_id),
  CONSTRAINT fk_bid_tender FOREIGN KEY (tender_id) REFERENCES tenders(id) ON DELETE CASCADE,
  CONSTRAINT fk_bid_supplier FOREIGN KEY (supplier_id) REFERENCES suppliers(user_id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE bid_revisions (
  id          BIGINT AUTO_INCREMENT PRIMARY KEY,
  bid_id      BIGINT NOT NULL,
  revision_no INT NOT NULL,
  amount_value DECIMAL(15,2) NOT NULL,
  doc_hash    VARCHAR(128),
  created_at  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  created_by  BIGINT NOT NULL,
  CONSTRAINT fk_rev_bid FOREIGN KEY (bid_id) REFERENCES bids(id) ON DELETE CASCADE,
  CONSTRAINT fk_rev_user FOREIGN KEY (created_by) REFERENCES users(id),
  UNIQUE KEY uq_rev (bid_id, revision_no)
) ENGINE=InnoDB;

CREATE TABLE bid_documents (
  id          BIGINT AUTO_INCREMENT PRIMARY KEY,
  bid_id      BIGINT NOT NULL,
  doc_code    VARCHAR(40) NOT NULL,
  file_name   VARCHAR(255) NOT NULL,
  stored_name VARCHAR(255) NOT NULL,
  mime_type   VARCHAR(120),
  size_bytes  BIGINT DEFAULT 0,
  uploaded_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_bdoc_bid FOREIGN KEY (bid_id) REFERENCES bids(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE eligibility_results (
  id           BIGINT AUTO_INCREMENT PRIMARY KEY,
  bid_id       BIGINT NOT NULL,
  criterion_id BIGINT NOT NULL,
  passed       TINYINT(1) NOT NULL,
  reason       VARCHAR(400),
  checked_at   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_er_bid FOREIGN KEY (bid_id) REFERENCES bids(id) ON DELETE CASCADE,
  CONSTRAINT fk_er_crit FOREIGN KEY (criterion_id) REFERENCES eligibility_criteria(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE bid_scores (
  id           BIGINT AUTO_INCREMENT PRIMARY KEY,
  bid_id       BIGINT NOT NULL,
  criterion_id BIGINT NOT NULL,
  evaluator_id BIGINT NOT NULL,
  score        DECIMAL(6,2) NOT NULL,
  comment      VARCHAR(400),
  scored_at    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY uq_score (bid_id, criterion_id, evaluator_id),
  CONSTRAINT fk_sc_bid FOREIGN KEY (bid_id) REFERENCES bids(id) ON DELETE CASCADE,
  CONSTRAINT fk_sc_crit FOREIGN KEY (criterion_id) REFERENCES evaluation_criteria(id) ON DELETE CASCADE,
  CONSTRAINT fk_sc_eval FOREIGN KEY (evaluator_id) REFERENCES users(id)
) ENGINE=InnoDB;

CREATE TABLE bid_evaluations (
  id            BIGINT AUTO_INCREMENT PRIMARY KEY,
  bid_id        BIGINT NOT NULL UNIQUE,
  weighted_score DECIMAL(6,2) NOT NULL DEFAULT 0,
  recommended   TINYINT(1) NOT NULL DEFAULT 0,
  evaluated_at  DATETIME NULL,
  CONSTRAINT fk_be_bid FOREIGN KEY (bid_id) REFERENCES bids(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE comparison_reports (
  id           BIGINT AUTO_INCREMENT PRIMARY KEY,
  tender_id    BIGINT NOT NULL,
  generated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  generated_by BIGINT NOT NULL,
  CONSTRAINT fk_cr_tender FOREIGN KEY (tender_id) REFERENCES tenders(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE comparison_entries (
  id            BIGINT AUTO_INCREMENT PRIMARY KEY,
  report_id     BIGINT NOT NULL,
  rank_no       INT NOT NULL,
  bid_id        BIGINT NOT NULL,
  amount_visible DECIMAL(15,2) NOT NULL,
  weighted_score DECIMAL(6,2) NOT NULL,
  final_score   DECIMAL(6,2) NOT NULL,
  CONSTRAINT fk_ce_report FOREIGN KEY (report_id) REFERENCES comparison_reports(id) ON DELETE CASCADE,
  CONSTRAINT fk_ce_bid FOREIGN KEY (bid_id) REFERENCES bids(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE awards (
  id            BIGINT AUTO_INCREMENT PRIMARY KEY,
  tender_id     BIGINT NOT NULL UNIQUE,
  winning_bid_id BIGINT NOT NULL,
  supplier_id   BIGINT NOT NULL,
  award_amount  DECIMAL(15,2) NOT NULL,
  rationale     VARCHAR(500),
  awarded_by    BIGINT NOT NULL,
  awarded_at    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  status        VARCHAR(20) NOT NULL DEFAULT 'ISSUED',
  CONSTRAINT fk_aw_tender FOREIGN KEY (tender_id) REFERENCES tenders(id) ON DELETE CASCADE,
  CONSTRAINT fk_aw_bid FOREIGN KEY (winning_bid_id) REFERENCES bids(id),
  CONSTRAINT fk_aw_sup FOREIGN KEY (supplier_id) REFERENCES suppliers(user_id),
  CONSTRAINT fk_aw_admin FOREIGN KEY (awarded_by) REFERENCES users(id)
) ENGINE=InnoDB;

CREATE TABLE notices (
  id         BIGINT AUTO_INCREMENT PRIMARY KEY,
  title      VARCHAR(160) NOT NULL,
  info       VARCHAR(600) NOT NULL,
  created_by BIGINT NOT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NULL,
  CONSTRAINT fk_notice_user FOREIGN KEY (created_by) REFERENCES users(id)
) ENGINE=InnoDB;

CREATE TABLE notifications (
  id         BIGINT AUTO_INCREMENT PRIMARY KEY,
  user_id    BIGINT NOT NULL,
  type       VARCHAR(40) NOT NULL,
  message    VARCHAR(500) NOT NULL,
  is_read    TINYINT(1) NOT NULL DEFAULT 0,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_ntf_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE audit_logs (
  id         BIGINT AUTO_INCREMENT PRIMARY KEY,
  actor_id   BIGINT NULL,
  action     VARCHAR(80) NOT NULL,
  entity_type VARCHAR(60),
  entity_id  VARCHAR(60),
  details    VARCHAR(600),
  ip         VARCHAR(64),
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_aud_user FOREIGN KEY (actor_id) REFERENCES users(id) ON DELETE SET NULL
) ENGINE=InnoDB;

CREATE TABLE deadline_jobs (
  id         BIGINT AUTO_INCREMENT PRIMARY KEY,
  tender_id  BIGINT NOT NULL,
  job_type   VARCHAR(40) NOT NULL,
  due_at     DATETIME NOT NULL,
  executed_at DATETIME NULL,
  status     VARCHAR(20) NOT NULL DEFAULT 'PENDING',
  CONSTRAINT fk_job_tender FOREIGN KEY (tender_id) REFERENCES tenders(id) ON DELETE CASCADE,
  KEY idx_job_due (status, due_at)
) ENGINE=InnoDB;