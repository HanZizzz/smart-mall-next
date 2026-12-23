-- 统一订单状态码（OrderStatusConstant 0-8）与字典
ALTER TABLE `order_info`
  MODIFY COLUMN `order_status` tinyint NULL DEFAULT 0
  COMMENT '订单状态（0:创建中 1:待付款 2:待发货 3:待收货 4:已完成 5:已取消 6:退款中 7:已退款 8:退款失败）';

DELETE FROM `dictionary` WHERE `dict_type` = 'order_status';

INSERT INTO `dictionary` (`dict_type`, `dict_code`, `dict_name`, `sort`, `status`) VALUES
('order_status', '0', '创建中', 1, 1),
('order_status', '1', '待付款', 2, 1),
('order_status', '2', '待发货', 3, 1),
('order_status', '3', '待收货', 4, 1),
('order_status', '4', '已完成', 5, 1),
('order_status', '5', '已取消', 6, 1),
('order_status', '6', '退款中', 7, 1),
('order_status', '7', '已退款', 8, 1),
('order_status', '8', '退款失败', 9, 1);
