
/*M!999999\- enable the sandbox mode */ 

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*M!100616 SET @OLD_NOTE_VERBOSITY=@@NOTE_VERBOSITY, NOTE_VERBOSITY=0 */;
DROP TABLE IF EXISTS `credit_allocations`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `credit_allocations` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `amount_applied` decimal(12,2) NOT NULL,
  `applied_at` datetime(6) NOT NULL,
  `charge_id` bigint(20) NOT NULL,
  `credit_id` bigint(20) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `FKsep3s70nsak5vg1d92afag76v` (`charge_id`),
  KEY `FKptsxjwfoeq2g96w0nnabsjtck` (`credit_id`),
  CONSTRAINT `FKptsxjwfoeq2g96w0nnabsjtck` FOREIGN KEY (`credit_id`) REFERENCES `tenant_credits` (`id`),
  CONSTRAINT `FKsep3s70nsak5vg1d92afag76v` FOREIGN KEY (`charge_id`) REFERENCES `rent_charges` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_uca1400_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `deposit_transactions`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `deposit_transactions` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `amount` decimal(12,2) NOT NULL,
  `notes` text DEFAULT NULL,
  `reference` varchar(150) DEFAULT NULL,
  `transaction_date` datetime(6) NOT NULL,
  `transaction_type` enum('ADJUSTMENT','DEDUCTION','RECEIPT','REFUND') NOT NULL,
  `deposit_id` bigint(20) NOT NULL,
  `related_charge_id` bigint(20) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `FKk6yvydeslgkye2lhhgd94s2qq` (`deposit_id`),
  KEY `FKictn26r22o52cn5pf2gwofaq5` (`related_charge_id`),
  CONSTRAINT `FKictn26r22o52cn5pf2gwofaq5` FOREIGN KEY (`related_charge_id`) REFERENCES `rent_charges` (`id`),
  CONSTRAINT `FKk6yvydeslgkye2lhhgd94s2qq` FOREIGN KEY (`deposit_id`) REFERENCES `security_deposits` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_uca1400_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `landlords`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `landlords` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `business_name` varchar(255) NOT NULL,
  `created_at` datetime(6) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKmwxg1mtc1u9yhxafv1qxb5mde` (`user_id`),
  CONSTRAINT `FK1u2i33ahunry1ayfiw1rmdib8` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_uca1400_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `leases`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `leases` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) DEFAULT NULL,
  `deposit_required` decimal(12,2) NOT NULL,
  `due_day_or_rule` varchar(100) DEFAULT NULL,
  `end_date` date DEFAULT NULL,
  `rent_amount` decimal(12,2) NOT NULL,
  `rent_frequency` enum('MONTHLY','QUARTERLY','YEARLY') NOT NULL,
  `start_date` date NOT NULL,
  `status` enum('ACTIVE','EXPIRED','PENDING_PAYMENT','TERMINATED') NOT NULL,
  `terminated_at` datetime(6) DEFAULT NULL,
  `tenant_id` bigint(20) NOT NULL,
  `unit_id` bigint(20) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `FKbvhw69fedufaa6on1xeibpvd0` (`tenant_id`),
  KEY `FK5noeykhrutapru4f8jnx75sm4` (`unit_id`),
  CONSTRAINT `FK5noeykhrutapru4f8jnx75sm4` FOREIGN KEY (`unit_id`) REFERENCES `units` (`id`),
  CONSTRAINT `FKbvhw69fedufaa6on1xeibpvd0` FOREIGN KEY (`tenant_id`) REFERENCES `tenants` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_uca1400_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `maintenance_access_tokens`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `maintenance_access_tokens` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) NOT NULL,
  `expires_at` datetime(6) NOT NULL,
  `revoked` bit(1) NOT NULL,
  `token_hash` varchar(64) NOT NULL,
  `lease_id` bigint(20) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK4h33vjdwn25b721n1egurnrnm` (`token_hash`),
  KEY `idx_maintenance_token_lease` (`lease_id`),
  CONSTRAINT `FK791wb1k8eykuip5fc8crxnjq1` FOREIGN KEY (`lease_id`) REFERENCES `leases` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_uca1400_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `maintenance_requests`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `maintenance_requests` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `cost` decimal(12,2) DEFAULT NULL,
  `description` text NOT NULL,
  `reported_at` datetime(6) NOT NULL,
  `resolved_at` datetime(6) DEFAULT NULL,
  `status` enum('CANCELLED','IN_PROGRESS','OPEN','RESOLVED') NOT NULL,
  `title` varchar(150) NOT NULL,
  `tenant_id` bigint(20) DEFAULT NULL,
  `unit_id` bigint(20) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `FKhxwtbrss818eo28uqkhvnumpr` (`tenant_id`),
  KEY `FKg0yit7sqjjsyy3vftm7tkkhq3` (`unit_id`),
  CONSTRAINT `FKg0yit7sqjjsyy3vftm7tkkhq3` FOREIGN KEY (`unit_id`) REFERENCES `units` (`id`),
  CONSTRAINT `FKhxwtbrss818eo28uqkhvnumpr` FOREIGN KEY (`tenant_id`) REFERENCES `tenants` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_uca1400_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `notifications`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `notifications` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `attempts` int(11) NOT NULL,
  `channel` enum('EMAIL','SMS') NOT NULL,
  `claimed_until` datetime(6) DEFAULT NULL,
  `created_at` datetime(6) NOT NULL,
  `last_error` varchar(500) DEFAULT NULL,
  `last_error_code` enum('CHANNEL_NOT_CONFIGURED','CIRCUIT_OPEN','INVALID_RECIPIENT','INVALID_REQUEST','NETWORK_ERROR','PROVIDER_AUTH_FAILED','PROVIDER_FORBIDDEN','PROVIDER_NOT_FOUND','PROVIDER_TIMEOUT','PROVIDER_UNAVAILABLE','RATE_LIMITED','RETRIES_EXHAUSTED','UNKNOWN') DEFAULT NULL,
  `last_http_status` int(11) DEFAULT NULL,
  `message_body` text NOT NULL,
  `next_attempt_at` datetime(6) NOT NULL,
  `notification_type` enum('BALANCE_UPDATE','LEASE_ENDING','MAINTENANCE_LINK','MAINTENANCE_UPDATE','OTHER','PASSWORD_RESET','PAYMENT_OVERDUE','PAYMENT_RECEIVED','RENT_CHARGE_ADDED','TENANT_ACTIVATED','TENANT_REPORT','UNIT_ASSIGNED') NOT NULL,
  `provider_reference` varchar(150) DEFAULT NULL,
  `recipient` varchar(255) NOT NULL,
  `sent_at` datetime(6) DEFAULT NULL,
  `status` enum('DELIVERED','FAILED','PENDING','SENDING','SENT') NOT NULL,
  `subject` varchar(200) DEFAULT NULL,
  `lease_id` bigint(20) DEFAULT NULL,
  `tenant_id` bigint(20) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_notifications_dispatch` (`status`,`next_attempt_at`),
  KEY `idx_notifications_tenant_created` (`tenant_id`,`created_at`),
  KEY `FKpsd4p1eeoaai947xcyqbyd55` (`lease_id`),
  CONSTRAINT `FKpsd4p1eeoaai947xcyqbyd55` FOREIGN KEY (`lease_id`) REFERENCES `leases` (`id`),
  CONSTRAINT `FKqjegl56prrnbxmjq7q8k5mav` FOREIGN KEY (`tenant_id`) REFERENCES `tenants` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=31 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_uca1400_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `password_reset_tokens`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `password_reset_tokens` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `account_id` bigint(20) NOT NULL,
  `account_type` varchar(20) NOT NULL,
  `expires_at` datetime(6) NOT NULL,
  `token_hash` varchar(64) NOT NULL,
  `used_at` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKajre85ybxavf1tt4omkrs5p6g` (`token_hash`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_uca1400_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `payment_allocations`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `payment_allocations` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `allocated_at` datetime(6) NOT NULL,
  `amount_allocated` decimal(12,2) NOT NULL,
  `charge_id` bigint(20) NOT NULL,
  `payment_id` bigint(20) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `FKa4km2mvnaocci71k7a2rfjc5d` (`charge_id`),
  KEY `FKf6kmlajje9ey0ae5kr2u71xdu` (`payment_id`),
  CONSTRAINT `FKa4km2mvnaocci71k7a2rfjc5d` FOREIGN KEY (`charge_id`) REFERENCES `rent_charges` (`id`),
  CONSTRAINT `FKf6kmlajje9ey0ae5kr2u71xdu` FOREIGN KEY (`payment_id`) REFERENCES `payments` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_uca1400_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `payment_claims`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `payment_claims` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `amount` decimal(12,2) NOT NULL,
  `created_at` datetime(6) NOT NULL,
  `reference` varchar(150) NOT NULL,
  `resolved_at` datetime(6) DEFAULT NULL,
  `status` enum('CONFIRMED','PENDING','REJECTED') NOT NULL,
  `lease_id` bigint(20) NOT NULL,
  `tenant_id` bigint(20) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKpr68txc01gmb208nljgkx89kp` (`reference`),
  KEY `FKcwru6fxgqf4clevb79h4cjdk0` (`lease_id`),
  KEY `FKm7533cxtuyfoncqp3o4fxtvvp` (`tenant_id`),
  CONSTRAINT `FKcwru6fxgqf4clevb79h4cjdk0` FOREIGN KEY (`lease_id`) REFERENCES `leases` (`id`),
  CONSTRAINT `FKm7533cxtuyfoncqp3o4fxtvvp` FOREIGN KEY (`tenant_id`) REFERENCES `tenants` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_uca1400_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `payments`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `payments` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `amount` decimal(12,2) NOT NULL,
  `notes` text DEFAULT NULL,
  `payment_date` datetime(6) NOT NULL,
  `payment_method` enum('BANK','CASH','MPESA','OTHER') NOT NULL,
  `reference` varchar(150) DEFAULT NULL,
  `landlord_id` bigint(20) NOT NULL,
  `lease_id` bigint(20) NOT NULL,
  `tenant_id` bigint(20) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKxqxnoljqu6mkrkwwcnfisx38` (`reference`),
  KEY `FKp6ro7nr35pa540dm5w7069tv` (`landlord_id`),
  KEY `FKl5j0lkn1y3yu1s31bq3g081a3` (`lease_id`),
  KEY `FK47pgal76pui0no18pwwcdd64m` (`tenant_id`),
  CONSTRAINT `FK47pgal76pui0no18pwwcdd64m` FOREIGN KEY (`tenant_id`) REFERENCES `tenants` (`id`),
  CONSTRAINT `FKl5j0lkn1y3yu1s31bq3g081a3` FOREIGN KEY (`lease_id`) REFERENCES `leases` (`id`),
  CONSTRAINT `FKp6ro7nr35pa540dm5w7069tv` FOREIGN KEY (`landlord_id`) REFERENCES `landlords` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=9 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_uca1400_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `properties`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `properties` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `address` varchar(255) NOT NULL,
  `created_at` datetime(6) NOT NULL,
  `description` text DEFAULT NULL,
  `name` varchar(150) NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `landlord_id` bigint(20) NOT NULL,
  `image_path` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `FK338ujw51k9kgbioknmglw6uca` (`landlord_id`),
  CONSTRAINT `FK338ujw51k9kgbioknmglw6uca` FOREIGN KEY (`landlord_id`) REFERENCES `landlords` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_uca1400_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `rent_charges`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `rent_charges` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `amount` decimal(12,2) NOT NULL,
  `charge_type` enum('OTHER','RENT','UTILITY') DEFAULT NULL,
  `created_at` datetime(6) NOT NULL,
  `description` varchar(150) DEFAULT NULL,
  `due_date` date NOT NULL,
  `period_end` date NOT NULL,
  `period_start` date NOT NULL,
  `status` enum('PAID','PARTIALLY_PAID','UNPAID','VOID') NOT NULL,
  `lease_id` bigint(20) NOT NULL,
  `last_reminder_at` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `FKoms85l30wtiupo5aqfj3hqfi1` (`lease_id`),
  CONSTRAINT `FKoms85l30wtiupo5aqfj3hqfi1` FOREIGN KEY (`lease_id`) REFERENCES `leases` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=9 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_uca1400_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `security_deposits`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `security_deposits` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `amount_received` decimal(12,2) NOT NULL,
  `amount_required` decimal(12,2) NOT NULL,
  `received_at` datetime(6) DEFAULT NULL,
  `status` enum('HELD','PARTIALLY_REFUNDED','PENDING','REFUNDED','SETTLED') NOT NULL,
  `lease_id` bigint(20) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_deposit_lease` (`lease_id`),
  CONSTRAINT `FKndtp2lpcel7acgjv8p5qf1vxd` FOREIGN KEY (`lease_id`) REFERENCES `leases` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_uca1400_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `tenant_credits`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `tenant_credits` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) NOT NULL,
  `original_amount` decimal(12,2) NOT NULL,
  `remaining_amount` decimal(12,2) NOT NULL,
  `status` enum('AVAILABLE','PARTIALLY_USED','REFUNDED','USED') NOT NULL,
  `landlord_id` bigint(20) NOT NULL,
  `lease_id` bigint(20) NOT NULL,
  `source_payment_id` bigint(20) DEFAULT NULL,
  `tenant_id` bigint(20) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `FKe97faedcei7bqa3tip38dff92` (`landlord_id`),
  KEY `FK6eyvcah6indi5hcwhrrodnug5` (`lease_id`),
  KEY `FKfsoiaiwmi1i4c5egyrkic0qtx` (`source_payment_id`),
  KEY `FK59w2bev3foodceonhirtos6vt` (`tenant_id`),
  CONSTRAINT `FK59w2bev3foodceonhirtos6vt` FOREIGN KEY (`tenant_id`) REFERENCES `tenants` (`id`),
  CONSTRAINT `FK6eyvcah6indi5hcwhrrodnug5` FOREIGN KEY (`lease_id`) REFERENCES `leases` (`id`),
  CONSTRAINT `FKe97faedcei7bqa3tip38dff92` FOREIGN KEY (`landlord_id`) REFERENCES `landlords` (`id`),
  CONSTRAINT `FKfsoiaiwmi1i4c5egyrkic0qtx` FOREIGN KEY (`source_payment_id`) REFERENCES `payments` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_uca1400_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `tenants`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `tenants` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) NOT NULL,
  `email` varchar(150) NOT NULL,
  `first_name` varchar(100) NOT NULL,
  `last_name` varchar(100) NOT NULL,
  `national_id` varchar(50) DEFAULT NULL,
  `phone` varchar(20) NOT NULL,
  `status` enum('ACTIVE','INACTIVE') NOT NULL,
  `account_activated_at` datetime(6) DEFAULT NULL,
  `password_hash` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK2d74g7acpo0pgsm3fbqlxiwjt` (`email`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_uca1400_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `units`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `units` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `default_rent_amount` decimal(12,2) NOT NULL,
  `description` text DEFAULT NULL,
  `status` enum('AVAILABLE','MAINTENANCE','OCCUPIED') NOT NULL,
  `unit_number` varchar(50) NOT NULL,
  `unit_type` varchar(50) DEFAULT NULL,
  `property_id` bigint(20) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_unit_property_number` (`property_id`,`unit_number`),
  CONSTRAINT `FKsvctmn06wdb9r366vjpvf88j3` FOREIGN KEY (`property_id`) REFERENCES `properties` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_uca1400_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `users`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `users` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) NOT NULL,
  `email` varchar(150) NOT NULL,
  `first_name` varchar(255) NOT NULL,
  `last_name` varchar(255) NOT NULL,
  `password` varchar(255) NOT NULL,
  `phone` varchar(255) NOT NULL,
  `role` enum('ADMIN','LANDLORD') NOT NULL,
  `username` varchar(150) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK6dotkott2kjsp8vw4d0m25fb7` (`email`),
  UNIQUE KEY `UKdu5v5sr43g5bfnji4vb8hg5s3` (`phone`),
  UNIQUE KEY `UKr43af9ap4edm43mmtq01oddj6` (`username`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_uca1400_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*M!100616 SET NOTE_VERBOSITY=@OLD_NOTE_VERBOSITY */;
