-- MySQL dump 10.13  Distrib 8.0.36, for Win64 (x86_64)
--
-- Host: localhost    Database: cos2204_project
-- ------------------------------------------------------
-- Server version	8.4.0

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Table structure for table `login_log`
--

DROP TABLE IF EXISTS `login_log`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `login_log` (
  `token` varchar(36) NOT NULL DEFAULT (uuid()),
  `emp_id` varchar(15) NOT NULL,
  `date_start` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `date_end` datetime DEFAULT NULL,
  `role` varchar(80) NOT NULL,
  PRIMARY KEY (`token`),
  KEY `working_emp_id` (`emp_id`),
  CONSTRAINT `working_emp_id` FOREIGN KEY (`emp_id`) REFERENCES `employees` (`id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `login_log`
--

LOCK TABLES `login_log` WRITE;
/*!40000 ALTER TABLE `login_log` DISABLE KEYS */;
INSERT INTO `login_log` VALUES ('00741be5-a11d-11ef-8d73-c6b435eaf91e','admin','2024-11-13 00:39:00',NULL,'เจ้าของร้าน'),('070a8e94-9bbf-11ef-8d73-c6b435eaf91e','admin','2024-11-06 04:43:43',NULL,'เจ้าของร้าน'),('093eab83-9cbd-11ef-8d73-c6b435eaf91e','admin','2024-11-07 11:01:58',NULL,'เจ้าของร้าน'),('0961f7bb-a0fc-11ef-8d73-c6b435eaf91e','admin','2024-11-12 20:43:02',NULL,'เจ้าของร้าน'),('0cb24dd1-9d2c-11ef-8d73-c6b435eaf91e','admin','2024-11-08 00:16:38',NULL,'เจ้าของร้าน'),('1edc3ded-9c73-11ef-8d73-c6b435eaf91e','admin','2024-11-07 02:12:52',NULL,'เจ้าของร้าน'),('257eb917-9b63-11ef-8d73-c6b435eaf91e','admin','2024-11-05 17:46:00',NULL,'เจ้าของร้าน'),('2a78c8ec-9f91-11ef-8d73-c6b435eaf91e','admin','2024-11-11 01:25:30',NULL,'เจ้าของร้าน'),('3106add7-9cbd-11ef-8d73-c6b435eaf91e','Z576441424','2024-11-07 11:03:05',NULL,'พนักงาน'),('39cc229b-a191-11ef-8d73-c6b435eaf91e','admin','2024-11-13 14:30:58','2024-11-13 14:31:04','เจ้าของร้าน'),('3a9db92b-a122-11ef-8d73-c6b435eaf91e','admin','2024-11-13 01:16:25',NULL,'เจ้าของร้าน'),('3d2b59bf-a191-11ef-8d73-c6b435eaf91e','admin','2024-11-13 14:31:04',NULL,'เจ้าของร้าน'),('42ed42d2-a19a-11ef-8d73-c6b435eaf91e','admin','2024-11-13 15:35:39',NULL,'เจ้าของร้าน'),('445ae385-9dd8-11ef-8d73-c6b435eaf91e','admin','2024-11-08 20:49:25',NULL,'เจ้าของร้าน'),('45024af4-9cbb-11ef-8d73-c6b435eaf91e','admin','2024-11-07 10:49:20','2024-11-07 10:49:48','เจ้าของร้าน'),('5598c780-9cbb-11ef-8d73-c6b435eaf91e','Z576441424','2024-11-07 10:49:48','2024-11-07 10:50:12','พนักงาน'),('57702816-9cb7-11ef-8d73-c6b435eaf91e','admin','2024-11-07 10:21:13','2024-11-07 10:49:20','เจ้าของร้าน'),('5d906019-9f7e-11ef-8d73-c6b435eaf91e','admin','2024-11-10 23:10:55',NULL,'เจ้าของร้าน'),('641cac8e-9cbb-11ef-8d73-c6b435eaf91e','admin','2024-11-07 10:50:12','2024-11-07 11:01:59','เจ้าของร้าน'),('648005fe-9b9a-11ef-8d73-c6b435eaf91e','admin','2024-11-06 00:21:28',NULL,'เจ้าของร้าน'),('6d5ebe57-a189-11ef-8d73-c6b435eaf91e','admin','2024-11-13 13:35:08',NULL,'เจ้าของร้าน'),('7b5308f7-9bbe-11ef-8d73-c6b435eaf91e','Z576441424','2024-11-06 04:39:48','2024-11-06 04:41:37','พนักงาน'),('897053fd-9c2e-11ef-8d73-c6b435eaf91e','admin','2024-11-06 18:01:56',NULL,'เจ้าของร้าน'),('8f376c76-9d0d-11ef-8d73-c6b435eaf91e','admin','2024-11-07 20:38:23','2024-11-07 21:42:53','เจ้าของร้าน'),('919c3475-9d16-11ef-8d73-c6b435eaf91e','admin','2024-11-07 21:42:52',NULL,'เจ้าของร้าน'),('9497555a-9d35-11ef-8d73-c6b435eaf91e','admin','2024-11-08 01:24:52',NULL,'เจ้าของร้าน'),('9f94274e-9b6f-11ef-8d73-c6b435eaf91e','admin','2024-11-05 19:15:19',NULL,'เจ้าของร้าน'),('bbad540c-9bbe-11ef-8d73-c6b435eaf91e','Z576441424','2024-11-06 04:41:36','2024-11-06 04:43:24','พนักงาน'),('bddabc23-9d21-11ef-8d73-c6b435eaf91e','admin','2024-11-07 23:02:51',NULL,'เจ้าของร้าน'),('c061bd7a-9cc8-11ef-8d73-c6b435eaf91e','admin','2024-11-07 12:25:50',NULL,'เจ้าของร้าน'),('d0bdec5b-9ae0-11ef-8d73-c6b435eaf91e','admin','2024-11-05 02:13:03',NULL,'เจ้าของร้าน'),('d59df7b1-9baf-11ef-8d73-c6b435eaf91e','admin','2024-11-06 02:54:57','2024-11-06 04:39:49','เจ้าของร้าน'),('dc6d5070-9c60-11ef-8d73-c6b435eaf91e','admin','2024-11-07 00:02:10',NULL,'เจ้าของร้าน'),('df575377-9c4a-11ef-8d73-c6b435eaf91e','admin','2024-11-06 21:24:46',NULL,'เจ้าของร้าน'),('ea2db350-9b59-11ef-8d73-c6b435eaf91e','admin','2024-11-05 16:39:55',NULL,'เจ้าของร้าน'),('f5cfe5ce-a11c-11ef-8d73-c6b435eaf91e','admin','2024-11-13 00:38:42',NULL,'เจ้าของร้าน'),('fb66e99d-9bbe-11ef-8d73-c6b435eaf91e','Z576441424','2024-11-06 04:43:23','2024-11-06 04:43:43','พนักงาน');
/*!40000 ALTER TABLE `login_log` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2024-11-13 15:51:35
