/*
 Navicat Premium Data Transfer

 Source Server         : yjh
 Source Server Type    : MySQL
 Source Server Version : 80026
 Source Host           : localhost:3306
 Source Schema         : yixiangjia

 Target Server Type    : MySQL
 Target Server Version : 80026
 File Encoding         : 65001

 Date: 04/04/2026 16:43:59
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for cart
-- ----------------------------
DROP TABLE IF EXISTS `cart`;
CREATE TABLE `cart`  (
  `id` int NOT NULL AUTO_INCREMENT,
  `user_id` int NULL DEFAULT NULL COMMENT '用户ID',
  `product_id` int NULL DEFAULT NULL COMMENT '物品ID',
  `quantity` int NULL DEFAULT 1 COMMENT '数量',
  `create_time` datetime(0) NULL DEFAULT NULL COMMENT '加入时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of cart
-- ----------------------------
INSERT INTO `cart` VALUES (1, 1, 1, 9, '2026-04-03 22:25:15');

-- ----------------------------
-- Table structure for favorite
-- ----------------------------
DROP TABLE IF EXISTS `favorite`;
CREATE TABLE `favorite`  (
  `id` int NOT NULL AUTO_INCREMENT,
  `user_id` int NOT NULL COMMENT '用户ID',
  `product_id` int NOT NULL COMMENT '收藏的商品或捐赠项目ID',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '收藏时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 7 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '用户收藏表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of favorite
-- ----------------------------
INSERT INTO `favorite` VALUES (1, 352448513, 3, '2026-04-03 23:27:57');
INSERT INTO `favorite` VALUES (2, 352448513, 4, '2026-04-03 23:36:21');
INSERT INTO `favorite` VALUES (3, 352448514, 5, '2026-04-04 11:16:04');
INSERT INTO `favorite` VALUES (4, 352448514, 8, '2026-04-04 13:01:46');
INSERT INTO `favorite` VALUES (5, 352448513, 8, '2026-04-04 13:02:14');
INSERT INTO `favorite` VALUES (6, 352448513, 9, '2026-04-04 15:17:38');

-- ----------------------------
-- Table structure for message
-- ----------------------------
DROP TABLE IF EXISTS `message`;
CREATE TABLE `message`  (
  `id` int NOT NULL AUTO_INCREMENT,
  `sender_id` int NOT NULL COMMENT '发送者ID',
  `receiver_id` int NOT NULL COMMENT '接收者ID',
  `product_id` int NULL DEFAULT NULL COMMENT '关联商品ID(可选)',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '消息内容',
  `msg_type` int NULL DEFAULT 0 COMMENT '0:文本, 1:图片',
  `is_read` tinyint NULL DEFAULT 0 COMMENT '0:未读, 1:已读',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0),
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 5 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of message
-- ----------------------------
INSERT INTO `message` VALUES (1, 352448513, 1, NULL, '您好客服，我有一笔退款申请需要咨询，订单号：2040305239495680000', 0, 1, '2026-04-04 16:24:48');
INSERT INTO `message` VALUES (2, 352448513, 1, NULL, '1', 0, 1, '2026-04-04 16:24:53');
INSERT INTO `message` VALUES (3, 1, 352448513, NULL, '您好，关于您的退款申请（订单：2040305239495680000），请问您方便补充说明情况吗？', 0, 1, '2026-04-04 16:25:26');
INSERT INTO `message` VALUES (4, 1, 352448513, NULL, '您好，关于您的退款申请（订单：2040305239495680000），请问您方便补充说明情况吗？', 0, 1, '2026-04-04 16:26:43');
INSERT INTO `message` VALUES (5, 1, 352448513, NULL, '1', 0, 1, '2026-04-04 16:31:05');

-- ----------------------------
-- Table structure for notice
-- ----------------------------
DROP TABLE IF EXISTS `notice`;
CREATE TABLE `notice`  (
  `id` int NOT NULL AUTO_INCREMENT,
  `title` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '公告标题',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '公告正文',
  `type` int NULL DEFAULT 0 COMMENT '类型：0规则, 1公益活动, 2物流通知',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '发布时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '平台公告表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of notice
-- ----------------------------
INSERT INTO `notice` VALUES (1, '测试', '测试的', 0, '2026-04-04 16:28:27');

-- ----------------------------
-- Table structure for orders
-- ----------------------------
DROP TABLE IF EXISTS `orders`;
CREATE TABLE `orders`  (
  `id` int NOT NULL AUTO_INCREMENT,
  `order_no` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '订单编号',
  `buyer_id` int NOT NULL COMMENT '买家或认领方ID',
  `seller_id` int NOT NULL COMMENT '卖家或发布方ID',
  `product_id` int NOT NULL COMMENT '物品ID',
  `order_type` int NOT NULL COMMENT '订单类型：0二手交易，1公益捐赠',
  `total_amount` decimal(10, 2) NULL DEFAULT 0.00 COMMENT '订单金额',
  `status` int NULL DEFAULT 0 COMMENT '状态：0待付款/待确认, 1已付款/待发货, 2运输中, 3已签收/已完成',
  `logistics_no` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '物流单号',
  `receiver_address` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '收件/接收地址',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 7 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '订单与物流表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of orders
-- ----------------------------
INSERT INTO `orders` VALUES (1, '2040084004639846400', 352448513, 1, 1, 0, 100.00, 1, NULL, '家', '2026-04-03 23:08:24');
INSERT INTO `orders` VALUES (2, '2040084739460935680', 352448513, 1, 2, 0, 0.01, 1, NULL, '家', '2026-04-03 23:11:19');
INSERT INTO `orders` VALUES (3, '2040267181970845696', 352448514, 352448513, 4, 0, 0.01, 3, NULL, '家', '2026-04-04 11:16:17');
INSERT INTO `orders` VALUES (4, '2040291558200311808', 352448513, 352448514, 7, 1, 0.00, 3, NULL, '家', '2026-04-04 12:53:09');
INSERT INTO `orders` VALUES (5, '2040296754120892416', 2, 352448514, 8, 1, 0.00, 1, NULL, '家', '2026-04-04 13:13:48');
INSERT INTO `orders` VALUES (6, '2040305239495680000', 352448513, 2, 6, 0, 0.01, 1, NULL, '家', '2026-04-04 13:47:31');

-- ----------------------------
-- Table structure for point_exchange
-- ----------------------------
DROP TABLE IF EXISTS `point_exchange`;
CREATE TABLE `point_exchange`  (
  `id` int NOT NULL AUTO_INCREMENT,
  `user_id` int NOT NULL COMMENT '兑换用户ID',
  `goods_id` int NOT NULL COMMENT '商品ID',
  `points_cost` int NOT NULL COMMENT '消耗积分',
  `status` int NULL DEFAULT 0 COMMENT '0=待发货, 1=已发货, 2=已完成',
  `logistics_no` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '物流单号',
  `receiver_address` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '收货地址',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '积分兑换订单表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of point_exchange
-- ----------------------------

-- ----------------------------
-- Table structure for point_goods
-- ----------------------------
DROP TABLE IF EXISTS `point_goods`;
CREATE TABLE `point_goods`  (
  `id` int NOT NULL AUTO_INCREMENT,
  `name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '商品名称',
  `image_url` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '商品图片',
  `required_points` int NOT NULL COMMENT '兑换所需积分',
  `stock` int NOT NULL DEFAULT 0 COMMENT '库存数量',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '添加时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '积分兑换商品表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of point_goods
-- ----------------------------
INSERT INTO `point_goods` VALUES (1, '测试的', 'http://localhost:8083/uploads/b6f2bc75-7689-40da-aa8c-ec7df9dd440a.jpg', 100, 10, '2026-04-04 16:32:40');

-- ----------------------------
-- Table structure for product
-- ----------------------------
DROP TABLE IF EXISTS `product`;
CREATE TABLE `product`  (
  `id` int NOT NULL AUTO_INCREMENT,
  `user_id` int NULL DEFAULT NULL COMMENT '发布人ID',
  `publish_type` int NULL DEFAULT NULL COMMENT '发布类型：0二手售卖，1公益捐赠',
  `category` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '品类',
  `brand` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '品牌',
  `condition_level` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '新旧程度',
  `price` decimal(10, 2) NULL DEFAULT NULL COMMENT '价格',
  `description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL COMMENT '物品描述',
  `image_url` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '图片链接',
  `destination` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '捐赠去向',
  `status` int NULL DEFAULT 0 COMMENT '状态：0待售/待认领，1已售/已认领，2下架',
  `create_time` datetime(0) NULL DEFAULT NULL COMMENT '发布时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 10 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of product
-- ----------------------------
INSERT INTO `product` VALUES (4, 352448513, 0, '上衣', '测试2', '99新', 0.01, '测试2', 'http://localhost:8083/uploads/3b6b3899-2596-4972-9040-f22de8be4fce.jpg', '', 1, '2026-04-03 23:36:12');
INSERT INTO `product` VALUES (5, 352448514, 0, '上衣', '测试收藏', '全新带吊牌', 0.01, '测试收藏', 'http://localhost:8083/uploads/12374abe-77c4-4703-a627-20354eb45876.jpg', '', 0, '2026-04-04 11:15:54');
INSERT INTO `product` VALUES (6, 2, 0, '上衣', '无', '全新带吊牌', 0.01, '测试', 'http://localhost:8083/uploads/34547af9-905e-465d-a84b-976ad4d8d35b.jpg', '', 1, '2026-04-04 12:47:28');
INSERT INTO `product` VALUES (7, 352448514, 1, '上衣', '无', '有轻微使用痕迹', 0.00, '测试', 'http://localhost:8083/uploads/11b7f04d-8e3d-41ef-b23c-91dc93e3d858.jpg', '随意', 1, '2026-04-04 12:52:39');
INSERT INTO `product` VALUES (8, 352448514, 1, '上衣', '测试', '全新带吊牌', 0.00, '测试', 'http://localhost:8083/uploads/7ed97754-10b3-44b2-bb87-edb8fba1bc9c.jpg', '测试', 1, '2026-04-04 13:01:40');
INSERT INTO `product` VALUES (9, 352448513, 1, '上衣', '测试', '全新带吊牌', 0.00, '测试', 'http://localhost:8083/uploads/c3ac8cdc-d1a8-43fb-a458-999b35311cc5.jpg', '山区', 1, '2026-04-04 15:17:31');

-- ----------------------------
-- Table structure for refund
-- ----------------------------
DROP TABLE IF EXISTS `refund`;
CREATE TABLE `refund`  (
  `id` int NOT NULL AUTO_INCREMENT,
  `order_id` int NOT NULL COMMENT '订单ID',
  `buyer_id` int NOT NULL COMMENT '买家ID',
  `reason` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '退款原因',
  `status` int NULL DEFAULT 0 COMMENT '状态：0=待处理, 1=已通过, 2=已拒绝',
  `evidence_url` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '退款凭证图片URL',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '退款申请表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of refund
-- ----------------------------
INSERT INTO `refund` VALUES (1, 6, 352448513, '111', 1, NULL, '2026-04-04 14:56:46');
INSERT INTO `refund` VALUES (2, 2, 352448513, '1', 1, NULL, '2026-04-04 16:42:00');

-- ----------------------------
-- Table structure for refund_evidence
-- ----------------------------
DROP TABLE IF EXISTS `refund_evidence`;
CREATE TABLE `refund_evidence`  (
  `id` int NOT NULL AUTO_INCREMENT,
  `refund_id` int NOT NULL COMMENT '关联退款申请ID',
  `uploader_id` int NOT NULL COMMENT '上传者ID（用户或管理员）',
  `evidence_url` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '凭证图片URL',
  `note` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '补充说明',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '上传时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '退款补充凭证表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of refund_evidence
-- ----------------------------

-- ----------------------------
-- Table structure for review
-- ----------------------------
DROP TABLE IF EXISTS `review`;
CREATE TABLE `review`  (
  `id` int NOT NULL AUTO_INCREMENT,
  `order_id` int NOT NULL,
  `reviewer_id` int NOT NULL,
  `score` tinyint NOT NULL DEFAULT 5,
  `content` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `create_time` datetime(0) NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of review
-- ----------------------------
INSERT INTO `review` VALUES (1, 4, 352448513, 5, '好耶', '2026-04-04 13:17:29');

-- ----------------------------
-- Table structure for user
-- ----------------------------
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `username` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '账号',
  `password` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '密码(MD5加密)',
  `real_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '真实姓名',
  `phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '联系方式',
  `role` tinyint NOT NULL DEFAULT 0 COMMENT '角色：0普通用户，1商家，2管理员',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `status` int NULL DEFAULT 1 COMMENT '账号状态：0待审核，1正常',
  `license_url` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '商家资质图片链接',
  `address` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '默认收货地址',
  `donation_preference` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '默认捐赠偏好(如仅捐儿童衣物)',
  `points` int NULL DEFAULT 0 COMMENT '用户当前积分',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 352448515 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '用户表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of user
-- ----------------------------
INSERT INTO `user` VALUES (-1618972670, '六套之力', 'e10adc3949ba59abbe56e057f20f883e', NULL, NULL, 1, '2026-04-03 16:09:37', 1, 'http://localhost:8083/uploads/fb45df82-b028-4513-8cb4-af0a4487cef8.png', NULL, NULL, 0);
INSERT INTO `user` VALUES (1, 'admin', 'e10adc3949ba59abbe56e057f20f883e', NULL, NULL, 2, '2026-04-03 14:50:34', 1, NULL, NULL, NULL, 0);
INSERT INTO `user` VALUES (2, '浙江义乌', 'e10adc3949ba59abbe56e057f20f883e', NULL, NULL, 1, '2026-04-03 15:44:46', 1, NULL, NULL, NULL, 0);
INSERT INTO `user` VALUES (352448513, 'zhangsan', 'e10adc3949ba59abbe56e057f20f883e', NULL, NULL, 0, '2026-04-03 18:05:34', 1, NULL, '家', '嘿嘿', 30);
INSERT INTO `user` VALUES (352448514, 'lisi', 'e10adc3949ba59abbe56e057f20f883e', NULL, NULL, 0, '2026-04-04 11:13:23', 1, NULL, '家', '哈哈', 30);

SET FOREIGN_KEY_CHECKS = 1;
