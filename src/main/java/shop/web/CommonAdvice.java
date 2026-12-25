package shop.web;

import org.springframework.beans.TypeMismatchException;
import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.validation.BindException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.ResponseStatus;

/** Общее для всех страниц. */
@ControllerAdvice
public class CommonAdvice {
    private final Cart cart;

    public CommonAdvice(Cart cart) {
        this.cart = cart;
    }

    /** Число рядом со ссылкой «Корзина» в шапке. */
    @ModelAttribute("cartCount")
    public int cartCount() {
        return cart.getCount();
    }

    /** Ошибки, которые контроллер не обработал сам: например, открыли несуществующий товар. */
    @ExceptionHandler({IllegalArgumentException.class, IllegalStateException.class})
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public String badRequest(RuntimeException e, Model model) {
        model.addAttribute("message", e.getMessage());
        return "error";
    }

    /** В поле пришло не то: буквы вместо числа, неизвестный статус. */
    @ExceptionHandler({TypeMismatchException.class, BindException.class})
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public String wrongInput(Model model) {
        model.addAttribute("message", "Проверьте введённые значения: в числовых полях должны быть только числа.");
        return "error";
    }
}
