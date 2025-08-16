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
-- Table structure for table `employees`
--

DROP TABLE IF EXISTS `employees`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `employees` (
  `timestamp` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `id` varchar(15) NOT NULL,
  `id_card` varchar(13) NOT NULL,
  `name` varchar(45) NOT NULL,
  `surname` varchar(45) NOT NULL,
  `tel_no` varchar(10) NOT NULL,
  `b-day` date NOT NULL,
  `password` varchar(128) NOT NULL,
  `new_user` tinyint DEFAULT '1',
  `role` varchar(80) NOT NULL DEFAULT 'พนักงาน',
  `salary` varchar(6) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `id_card_no_UNIQUE` (`id_card`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `employees`
--

LOCK TABLES `employees` WRITE;
/*!40000 ALTER TABLE `employees` DISABLE KEYS */;
INSERT INTO `employees` VALUES ('2024-10-26 22:58:45','admin','1100101110110','Admin','Systems','0612345978','2010-10-10','07480fb9e85b9396af06f006cf1c95024af2531c65fb505cfbd0add1e2f31573',0,'เจ้าของร้าน','30000'),('2024-10-27 00:28:27','Z576441424','1102121050556','สมหมาย','ใจบุญ','0812346698','2000-02-29','07480fb9e85b9396af06f006cf1c95024af2531c65fb505cfbd0add1e2f31573',0,'พนักงาน','8000'),('2024-11-07 21:38:22','Z578399035','9789487484687','มานี','สุขสรรค์','0678786464','1994-01-12','025acacf33feac46688883297f8292d1357885a83fdb2e2dc985e972ad44ada1',1,'ผู้จัดการ','25000');
/*!40000 ALTER TABLE `employees` ENABLE KEYS */;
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
