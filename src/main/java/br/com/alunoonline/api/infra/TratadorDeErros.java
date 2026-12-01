package br.com.alunoonline.api.infra;

import br.com.alunoonline.api.dtos.DadosErroValidacao;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.List;

@RestControllerAdvice
public class TratadorDeErros {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public List<DadosErroValidacao> tratarErroDeValidacao(MethodArgumentNotValidException exception) {
        return exception.getFieldErrors()
                .stream()
                .map(DadosErroValidacao::new)
                .toList();
    }
}
