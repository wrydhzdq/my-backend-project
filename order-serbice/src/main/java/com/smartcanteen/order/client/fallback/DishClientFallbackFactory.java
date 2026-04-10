package com.smartcanteen.order.client.fallback;

import com.smartcanteen.order.client.DishClient;
import com.smartcanteen.order.dto.DishDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class DishClientFallbackFactory implements FallbackFactory<DishClient> {

    @Override
    public DishClient create(Throwable cause) {
        log.error("DishClient调用失败: {}", cause.getMessage());
        return new DishClient() {
            @Override
            public DishDTO getDishById(Long dishId) {
                log.error("获取菜品信息失败，dishId={}", dishId);
                return null;
            }

            @Override
            public boolean decreaseStock(Long dishId, Integer quantity) {
                log.error("扣减库存失败，dishId={}, quantity={}", dishId, quantity);
                return false;
            }

            // 新增：恢复库存熔断
            @Override
            public boolean increaseStock(Long dishId, Integer quantity) {
                log.error("恢复库存失败，dishId={}, quantity={}", dishId, quantity);
                return false;
            }
        };
    }
}