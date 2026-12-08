import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
/*
상품 가격이 10,000원이다.
할인율은 10%이다.
할인 적용 후 가격은 9,000원이다.
할인율이 0%이면 원래 가격을 반환한다.
할인율이 100%이면 최종 가격은 0원이다.
음수 가격과 100% 초과 할인율은 허용하지 않는다. */

class DiscountCalculator {

    @Test
    void 상품할인계산() {
        double price = 10000;
        double discountRate = 10;
        double discountAfterPrice = 9000.0;
        
        assertEquals(discountAfterPrice, DiscountCalculator.calculateDiscountedPrice(price, discountRate));
    }

    public static double calculateDiscountedPrice(double price, double discountRate) {
        if (price < 0 || discountRate < 0 || discountRate > 100) {
            throw new IllegalArgumentException("Invalid price or discount rate");
        }
        return price * (1 - discountRate / 100);
    }

}

