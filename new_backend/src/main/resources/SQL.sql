
CREATE TABLE `user` (
                        `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '用户唯一标识',
                        `username` VARCHAR(255) NOT NULL UNIQUE COMMENT '用户名（唯一）',
                        `account` VARCHAR(255) COMMENT '用户昵称（可选）',
                        `password_hash` VARCHAR(255) NOT NULL COMMENT 'MD5加密后的密码',
                        `email` VARCHAR(255) COMMENT '邮箱地址（可选）',
                        `address` VARCHAR(500) COMMENT '地址',
                        `avatar` VARCHAR(500) COMMENT '头像URL',
                        `role` VARCHAR(255) COMMENT '角色',
                        PRIMARY KEY (`id`),
                        UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

CREATE TABLE `costom` (
                        `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '用户唯一标识',
                        `username` VARCHAR(255) NOT NULL UNIQUE COMMENT '用户名（唯一）',
                        `account` VARCHAR(255) COMMENT '用户昵称（可选）',
                        `password_hash` VARCHAR(255) NOT NULL COMMENT 'MD5加密后的密码',
                        `email` VARCHAR(255) COMMENT '邮箱地址（可选）',
                        `address` VARCHAR(500) COMMENT '地址',
                        `avatar` VARCHAR(500) COMMENT '头像URL',
                        `phone` VARCHAR(255) COMMENT '电话',
                        `role` VARCHAR(255) COMMENT '角色',
                        PRIMARY KEY (`id`),
                        UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='客户表';

-- 创建汽车商品表（包含图片字段）
CREATE TABLE car_product (
                             id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '商品ID',
                             brand VARCHAR(100) NOT NULL COMMENT '品牌ID',
                             model VARCHAR(100) NOT NULL COMMENT '车型',
                             price DECIMAL(12,2) NOT NULL COMMENT '价格',
                             year INT COMMENT '年份',
                             color VARCHAR(50) COMMENT '颜色',
                             stock_quantity INT DEFAULT 0 COMMENT '库存数量',
                             image_url VARCHAR(500) COMMENT '商品主图URL',
                             status TINYINT DEFAULT 1 COMMENT '商品状态(0-下架,1-上架)',
                             create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                             update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                             INDEX idx_status (status),
                             INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='汽车商品表';
alter table goods
    modify id bigint auto_increment comment '商品ID';
alter table car_product
    add costom_id bigint null comment '卖家id';

alter table goods
    auto_increment = 1;

INSERT INTO car_product (brand,model, price, year, color, stock_quantity, image_url, status) VALUES
                                                                                                                  ('奔驰',  'Model S', 799900.00, 2023, '珍珠白', 5, 'https://ts2.tc.mm.bing.net/th/id/OIP-C.EEljVxwJzpEQY3ROhizM0wHaE8?w=160&h=108&c=7&qlt=90&bgcl=f65643&r=0&o=6&dpr=1.3&pid=13.1', 1),
                                                                                                                  ('本田',  'X5', 689900.00, 2023, '碳素黑', 3, 'https://ts2.tc.mm.bing.net/th/id/OIP-C.EEljVxwJzpEQY3ROhizM0wHaE8?w=160&h=108&c=7&qlt=90&bgcl=f65643&r=0&o=6&dpr=1.3&pid=13.1', 1),
                                                                                                                  ('大众', 'A6L', 419800.00, 2023, '天云灰', 8, 'https://ts2.tc.mm.bing.net/th/id/OIP-C.EEljVxwJzpEQY3ROhizM0wHaE8?w=160&h=108&c=7&qlt=90&bgcl=f65643&r=0&o=6&dpr=1.3&pid=13.1', 1),
                                                                                                                  ('凯迪拉克',  'Cayenne', 1098000.00, 2023, '熔岩橙', 2, 'https://ts2.tc.mm.bing.net/th/id/OIP-C.EEljVxwJzpEQY3ROhizM0wHaE8?w=160&h=108&c=7&qlt=90&bgcl=f65643&r=0&o=6&dpr=1.3&pid=13.1', 1),
                                                                                                                  ('宝马', 'Model 3', 229900.00, 2023, '深海蓝', 12, 'https://ts2.tc.mm.bing.net/th/id/OIP-C.EEljVxwJzpEQY3ROhizM0wHaE8?w=160&h=108&c=7&qlt=90&bgcl=f65643&r=0&o=6&dpr=1.3&pid=13.1', 1);

CREATE TABLE article (
                         id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '文章ID',
                         title VARCHAR(200) NOT NULL COMMENT '文章标题',
                         author_custom_id BIGINT NOT NULL COMMENT '文章作者自定义ID',
                         summary VARCHAR(500) COMMENT '文章摘要',
                         cover_image VARCHAR(500) COMMENT '文章头图URL',
                         status TINYINT DEFAULT 1 COMMENT '文章状态(0-下架,1-上架)',
                         description VARCHAR(500) COMMENT '内容',
                         create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                         update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                         INDEX idx_author (author_custom_id),
                         INDEX idx_status (status),
                         INDEX idx_create_time (create_time),
                         INDEX idx_title (title(20))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文章表';

-- 插入文章数据
INSERT INTO article (title, author_custom_id, summary, cover_image, status) VALUES
                                                                                ('深入理解Spring Boot核心原理', 1, '本文详细解析Spring Boot的自动配置、起步依赖等核心特性...', 'https://example.com/images/spring-boot-cover.jpg', 1),
                                                                                ('微服务架构设计与实践', 1, '探讨微服务架构的设计原则、技术选型及实际应用场景...', 'https://example.com/images/microservices-cover.jpg', 1),
                                                                                ('数据库优化技巧大全', 2, '分享SQL优化、索引设计、查询性能提升等实用技巧...', 'https://example.com/images/database-optimization.jpg', 0),
                                                                                ('前端框架比较：React vs Vue', 3, '对比分析React和Vue两大前端框架的特点和适用场景...', 'https://example.com/images/react-vue-comparison.jpg', 1),
                                                                                ('云计算发展趋势分析', 4, '分析当前云计算技术发展趋势和未来展望...', 'https://example.com/images/cloud-computing-trends.jpg', 1);

CREATE TABLE goods (
                       id BIGINT PRIMARY KEY COMMENT '商品ID',
                       goods_name VARCHAR(200) NOT NULL COMMENT '商品名称',
                       goods_price DECIMAL(12,2) NOT NULL COMMENT '商品价格',
                       goods_attribute VARCHAR(100) COMMENT '商品属性',
                       goods_status VARCHAR(20) DEFAULT '上架' COMMENT '商品状态',
                       category_id BIGINT COMMENT '分类ID',
                       stock_quantity INT DEFAULT 0 COMMENT '库存数量',
                       image_url VARCHAR(500) COMMENT '商品图片URL',
                       costomId BIGINT COMMENT '商家ID',
                       create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                       update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                       INDEX idx_status (goods_status),
                       INDEX idx_category (category_id),
                       INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品表';

-- 插入商品数据
INSERT INTO goods (id, goods_name, goods_price, goods_attribute, goods_status, category_id, stock_quantity, image_url, create_time,costomId) VALUES
                                                                                                                                        (1, '汽车保养服务', 10.00, '人工服务', '上架', 1, 999, 'https://example.com/images/car-maintenance.jpg', '2025-11-22 20:39:00',1),
                                                                                                                                        (2, '理想汽车配件', 100.00, '在售商品', '上架', 2, 50, 'https://example.com/images/ideal-car-parts.jpg', '2025-11-22 20:39:00',1),
                                                                                                                                        (3, '全合成机油', 299.00, '促销商品', '上架', 3, 100, 'https://example.com/images/motor-oil.jpg', '2025-11-22 20:40:00',1);

-- 添加标注列到商品表
ALTER TABLE goods ADD COLUMN (
    remark VARCHAR(500) COMMENT '商品标注'
    );

-- 更新现有数据的标注列（可选）
UPDATE goods SET remark = '自营' WHERE id = 1;
UPDATE goods SET remark = '自营' WHERE id = 2;
UPDATE goods SET remark = '非自营' WHERE id = 3;

CREATE TABLE `order` (
                         id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '订单ID',
                         order_number VARCHAR(50) NOT NULL UNIQUE COMMENT '订单编号',
                         custom_id BIGINT NOT NULL COMMENT '客户ID',
                         goods_id BIGINT NOT NULL COMMENT '商品ID',
                         total_amount DECIMAL(12,2) NOT NULL COMMENT '订单总金额',
                         order_status TINYINT DEFAULT 1 COMMENT '订单状态(1-待支付,2-已支付,3-配送中,4-已完成,5-已取消)',
                         payment_method VARCHAR(20) COMMENT '支付方式',
                         payment_time DATETIME COMMENT '支付时间',
                         shipping_address VARCHAR(500) COMMENT '收货地址',
                         contact_phone VARCHAR(20) COMMENT '联系电话',
                         recipient_name VARCHAR(50) COMMENT '收货人姓名',
                         order_remark TEXT COMMENT '订单备注',
                         create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                         update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                         INDEX idx_order_number (order_number),
                         INDEX idx_custom_id (custom_id),
                         INDEX idx_car_id (goods_id),
                         INDEX idx_status (order_status),
                         INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单表';
-- 插入订单数据
INSERT INTO `order` (order_number, custom_id, goods_id, total_amount, order_status, payment_method, payment_time, shipping_address, contact_phone, recipient_name, order_remark) VALUES
                                                                                                                                                                                   ('ORD202511220001', 1, 1, 1580.00, 2, '支付宝', '2025-11-22 21:00:00', '北京市朝阳区建国路100号', '13800138001', '张三', '请尽快发货'),
                                                                                                                                                                                   ('ORD202511220002', 1, 1, 2999.00, 1, NULL, NULL, '上海市浦东新区陆家嘴金融中心', '13900139002', '李四', '配件需要原厂包装'),
                                                                                                                                                                                   ('ORD202511220003', 2, 2, 520.50, 3, '微信支付', '2025-11-22 20:45:00', '广州市天河区珠江新城', '13600136003', '王五', '周末配送');

CREATE TABLE activity (
                          id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '活动ID',
                          name VARCHAR(200) NOT NULL COMMENT '活动名称',
                          description TEXT COMMENT '活动描述',
                          start_time DATETIME NOT NULL COMMENT '开始时间',
                          end_time DATETIME NOT NULL COMMENT '结束时间',
                          location VARCHAR(500) COMMENT '活动地点',
                          status TINYINT DEFAULT 1 COMMENT '状态：1-待开始，2-进行中，3-已结束',
                          max_participants INT COMMENT '最大参与人数',
                          current_participants INT DEFAULT 0 COMMENT '当前参与人数',
                          created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
                          updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) COMMENT='活动表';
alter table activity
    add image_url varchar(500) null comment '活动封面';
-- 插入汽车相关活动示例数据
INSERT INTO activity (name, description, start_time, end_time, location, status, max_participants, current_participants) VALUES
-- 已结束的汽车活动 (状态3)
('2024北京国际汽车展览会', '年度最大规模汽车展览，展示最新车型和前沿汽车技术，包括新能源、智能驾驶等创新成果。', '2024-04-25 09:00:00', '2024-05-04 18:00:00', '北京中国国际展览中心', 3, 50000, 48750),
('夏季越野车试驾体验日', '提供多款热门越野车型试驾，体验专业越野场地，专业教练现场指导。', '2024-06-15 08:30:00', '2024-06-15 17:30:00', '北京越野体验基地', 3, 200, 196),
('经典老爷车鉴赏会', '展示珍贵经典老爷车，包括上世纪50-70年代的经典车型，汽车收藏家分享收藏故事。', '2024-07-20 10:00:00', '2024-07-20 16:00:00', '上海汽车博物馆', 3, 150, 145),
('新能源汽车技术论坛', '探讨新能源汽车发展趋势，电池技术、充电设施建设等行业热点话题。', '2024-08-10 09:00:00', '2024-08-10 17:00:00', '深圳会展中心', 3, 300, 288),

-- 进行中的汽车活动 (状态2)
('秋季SUV车型对比试驾会', '多品牌SUV车型集中展示和试驾，专业评测人员现场讲解各车型特点。', '2024-10-08 09:00:00', '2024-10-20 18:00:00', '杭州国际赛车场', 2, 1000, 876),
('汽车保养知识公开课', '专业技师讲解汽车日常保养技巧，延长汽车使用寿命，降低维修成本。', '2024-11-05 14:00:00', '2024-11-05 17:00:00', '广州汽车维修培训中心', 2, 100, 89),
('智能驾驶技术体验周', '体验最新智能驾驶辅助系统，包括自动泊车、自适应巡航等先进功能。', '2024-11-01 10:00:00', '2024-11-07 20:00:00', '成都智能汽车体验中心', 2, 800, 734),

-- 待开始的汽车活动 (状态1)
('2024广州国际汽车展览会', '南方地区最大规模车展，众多新车首发亮相，涵盖豪华、新能源、性能车等多个品类。', '2024-11-22 09:00:00', '2024-12-01 18:00:00', '广州国际会展中心', 1, 40000, 21500),
('冬季冰雪驾驶训练营', '专业冰雪路面驾驶技巧培训，提高冬季行车安全性，配备专业教练和装备。', '2024-12-15 08:30:00', '2024-12-17 17:00:00', '哈尔滨冰雪试驾基地', 1, 120, 78),
('新年豪车鉴赏夜', '豪华品牌最新车型鉴赏，香槟晚宴，与汽车设计师面对面交流。', '2024-12-31 19:00:00', '2025-01-01 01:00:00', '北京宝格丽酒店', 1, 200, 156),
('F1观赛体验活动', '组织观看F1中国大奖赛，包含门票、交通和赛事解说，感受顶级赛车魅力。', '2025-04-19 09:00:00', '2025-04-21 18:00:00', '上海国际赛车场', 1, 500, 342),

-- 不同类型的汽车活动
('家庭用车选购指南讲座', '针对家庭用户讲解如何选择合适的家用车，包括空间、安全、经济性等考量因素。', '2024-11-30 14:00:00', '2024-11-30 16:30:00', '北京家庭汽车文化中心', 1, 150, 112),
('环保电动车城市巡游', '电动车车队城市巡游，宣传环保出行理念，体验电动车驾驶乐趣。', '2024-12-07 09:30:00', '2024-12-07 16:30:00', '上海市区指定路线', 1, 50, 38),
('越野改装技术交流会', '越野车改装专家分享改装经验和技术，展示改装案例和性能提升方案。', '2024-11-25 13:30:00', '2024-11-25 17:30:00', '重庆越野改装基地', 2, 80, 67),

-- 不限人数的汽车线上活动
('汽车摄影技巧在线课程', '专业汽车摄影师在线教学，学习如何拍摄出高质量的汽车照片和视频。', '2024-12-01 20:00:00', '2025-01-15 22:00:00', '线上直播平台', 1, 0, 458),
('二手车选购避坑指南', '二手车评估专家在线讲解如何选购二手车，识别事故车、泡水车等风险。', '2024-11-28 19:30:00', '2024-11-28 21:30:00', '抖音/视频号直播', 1, 0, 325),

-- 即将开始的汽车活动
('圣诞主题车友聚会', '圣诞装饰主题车友聚会，车辆展示、美食交流、礼品交换等丰富环节。', '2024-12-24 18:00:00', '2024-12-24 22:00:00', '北京朝阳公园停车场', 1, 300, 254),
('年度汽车模型收藏展', '汽车模型收藏爱好者交流展示，稀有车模拍卖，模型制作大师现场演示。', '2024-12-10 10:00:00', '2024-12-12 18:00:00', '上海模型展览馆', 1, 800, 567),

-- 小型精品汽车活动
('高性能跑车赛道体验日', '兰博基尼、法拉利等超跑赛道体验，专业教练指导，感受极限驾驶乐趣。', '2024-12-08 09:00:00', '2024-12-08 17:00:00', '珠海国际赛车场', 1, 30, 28),
('经典摩托车复古骑行', '经典摩托车骑行活动，复古装扮，城市巡游，展现摩托车文化魅力。', '2024-11-23 09:30:00', '2024-11-23 16:30:00', '成都市区及周边', 2, 60, 52),

-- 商务汽车活动
('汽车经销商年度峰会', '汽车经销商交流会议，探讨市场趋势、销售策略和售后服务提升方案。', '2024-12-12 09:00:00', '2024-12-13 17:00:00', '武汉国际会议中心', 1, 500, 387),
('汽车金融产品说明会', '汽车贷款、租赁、保险等金融产品介绍，帮助消费者了解购车金融方案。', '2024-11-29 14:00:00', '2024-11-29 17:00:00', '深圳金融大厦', 1, 200, 156),

-- 赛车相关活动
('卡丁车竞速体验赛', '卡丁车赛道体验和比赛，分组竞技，适合初学者和进阶玩家。', '2024-11-30 10:00:00', '2024-11-30 18:00:00', '北京卡丁车俱乐部', 1, 100, 89),
('汽车漂移技术培训班', '专业漂移车手现场教学，学习漂移基础技巧和安全注意事项。', '2024-12-05 09:00:00', '2024-12-07 17:00:00', '天津漂移训练场', 1, 40, 35),

-- 汽车文化类活动
('汽车电影之夜', '露天汽车电影放映，复古汽车展示，营造美式汽车文化氛围。', '2024-11-22 18:30:00', '2024-11-22 22:30:00', '北京露天汽车影院', 1, 200, 178),
('汽车音响改装大赛', '汽车音响改装作品展示和比赛，专业评委评分，体验极致汽车音响效果。', '2024-12-15 10:00:00', '2024-12-15 18:00:00', '广州音响改装中心', 1, 150, 124);

create table config
(
    id          BIGINT auto_increment comment 'ID',
    imageURL    varchar(500) null comment '图片',
    description varchar(500) null comment '描述',
    href VARCHAR(500) comment '链接',
    type VARCHAR(255) comment '类型',
    constraint config_pk
        primary key (id)
)
    comment '配置表';
alter table config
    add status tinyint null comment '1:启用,0:禁用';
alter table config
    add carName varchar(255) null after id;
alter table config
    add sales_data JSON null;
-- 查看 ID=12 的数据
SELECT
    id,
    sales_data,
    LENGTH(sales_data) as data_length,
    JSON_VALID(sales_data) as is_valid_json,
    JSON_TYPE(sales_data) as json_type
FROM config
WHERE id = 12;
INSERT INTO config (imageURL, description, href, carId, status, type, carName, sales_data)
VALUES ('http://example.com/image.jpg', '这是一个描述', 'http://example.com', 1, 1, '类型', '汽车名', '{"2021": 150, "2022": 300, "2023": 450}');
create table comment
(
    id          bigint auto_increment
        primary key,
    costom_id   bigint       null,
    article_id  bigint       null,
    description varchar(500) null,
    create_time datetime     null,
    constraint comment_article_id_fk
        foreign key (article_id) references article (id),
    constraint comment_costom_id_fk
        foreign key (costom_id) references costom (id)
);

