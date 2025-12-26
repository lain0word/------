create database drug_store;
use drug_store;
create table category(
  id int auto_increment primary key,
  name varchar(100) not null,
  descp varchar(500)
);
create table drug(
  id int auto_increment primary key,
  name varchar(100) not null,
  photoUrl varchar(500),
  price double,
  descp varchar(500),
  release_date date,
  cat_id int,
  quantity int default 0 comment '库存数量',
  foreign key (cat_id) references category(id)
);
create table t_user(
   id int auto_increment primary key,
   username varchar(200) not null, # 登录用户名
   password varchar(200) not null, # 登录密码，经BCrypt算法加密
   active int(1) default 1 # 1用户可用，0 用户不可用
);
create table t_role(
   id int auto_increment primary key,
   role varchar(200) # 角色名
);
create table t_user_role(
   id int auto_increment primary key,
   user_id int references t_user(id),  #引用用户
   role_id int references t_role(id)   #引用角色
);

# 库存管理相关表
create table drug_stock(
  id int auto_increment primary key,
  drug_id int not null comment '药品ID，关联drug表',
  current_stock int not null default 0 comment '当前库存数量',
  min_stock int not null default 0 comment '最低库存警戒线',
  max_stock int not null default 9999 comment '最高库存限制',
  last_updated datetime default current_timestamp on update current_timestamp comment '最后更新时间',
  foreign key (drug_id) references drug(id)
);

-- 更新现有数据中的NULL值
UPDATE drug_stock SET current_stock = 0 WHERE current_stock IS NULL;
UPDATE drug_stock SET min_stock = 0 WHERE min_stock IS NULL;
UPDATE drug_stock SET max_stock = 9999 WHERE max_stock IS NULL;

create table stock_transaction(
  id int auto_increment primary key,
  drug_id int not null comment '药品ID',
  transaction_type enum('IN', 'OUT') not null comment '交易类型：IN入库，OUT出库',
  quantity int not null comment '交易数量',
  operator varchar(50) not null comment '操作员',
  transaction_date datetime default current_timestamp comment '交易时间',
  remark varchar(200) comment '备注',
  related_order varchar(50) comment '关联订单号',
  foreign key (drug_id) references drug(id)
);

insert into category(name, descp)
  values ('抗生素','用于治疗细菌感染的药物'),
        ('解热镇痛药','用于退烧和缓解疼痛的药物'),
        ('心血管药','用于治疗心血管疾病的药物'),
        ('消化系统药','用于治疗消化系统疾病的药物'),
        ('呼吸系统药','用于治疗呼吸系统疾病的药物');

insert into drug (name, photoUrl, price, descp, release_date, cat_id, quantity)
  values ('阿莫西林胶囊', '/photo/001.jpg', 25.50, '广谱抗生素，用于治疗细菌感染', '2024-01-15', 1, 100),
        ('布洛芬片', '/photo/002.jpg', 12.80, '解热镇痛药，用于退烧和缓解疼痛', '2024-02-20', 2, 200),
        ('阿司匹林肠溶片', '/photo/003.jpg', 8.90, '心血管疾病预防用药', '2024-03-10', 3, 150);
insert into drug (name, photoUrl, price, descp, release_date, cat_id, quantity)
  values ('奥美拉唑胶囊', '/photo/001.jpg', 18.60, '用于治疗胃酸过多和胃溃疡', '2024-01-25', 4, 80),
        ('氨溴索口服液', '/photo/002.jpg', 22.30, '用于治疗咳嗽和痰多', '2024-02-15', 5, 120),
        ('头孢克肟胶囊', '/photo/003.jpg', 35.70, '第三代头孢菌素类抗生素', '2024-03-05', 1, 90);
insert into drug (name, photoUrl, price, descp, release_date, cat_id, quantity)
  values ('硝苯地平缓释片', '/photo/001.jpg', 15.40, '用于治疗高血压和心绞痛', '2024-01-30', 3, 110),
        ('蒙脱石散', '/photo/002.jpg', 9.20, '用于治疗急慢性腹泻', '2024-02-10', 4, 180),
        ('复方甘草片', '/photo/003.jpg', 6.80, '用于镇咳祛痰', '2024-03-20', 5, 160);

# 为drug_stock表添加初始数据
insert into drug_stock(drug_id, current_stock, min_stock, max_stock)
  values (1, 100, 20, 500),
         (2, 200, 30, 600),
         (3, 150, 25, 400),
         (4, 80, 15, 300),
         (5, 120, 20, 400);

# 为stock_transaction表添加初始数据
insert into stock_transaction(drug_id, transaction_type, quantity, operator, remark)
  values (1, 'IN', 200, 'admin', '首次入库'),
         (2, 'IN', 300, 'admin', '首次入库'),
         (1, 'OUT', 50, 'admin', '销售出库'),
         (3, 'IN', 100, 'admin', '首次入库');

insert into t_user(username,password) values('admin','$2a$10$9E1pQN4N0R/Jn/HZ076hfuQr1oW8z8P/7BxhU1h0o4HqXh0o4HqXh0'), ('bob','$2a$10$TzAj1oaZ5te7t1MgFg2wE.9.Ll2H9q6J4HqXh0o4HqXh0o4HqXh0');
insert into t_role(role) values('ROLE_admin'), ('ROLE_normal');
insert into t_user_role(user_id, role_id) VALUES (1,1), (2,2);

# 添加索引以优化查询性能
create index idx_drug_cat_id on drug(cat_id);
create index idx_drug_stock_drug_id on drug_stock(drug_id);
create index idx_stock_transaction_drug_id on stock_transaction(drug_id);
create index idx_stock_transaction_type on stock_transaction(transaction_type);
create index idx_stock_transaction_date on stock_transaction(transaction_date);
create index idx_stock_transaction_operator on stock_transaction(operator);

