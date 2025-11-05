package ar.edu.utn.frba.dds;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
@SpringBootApplication(scanBasePackages = "ar.edu.utn.frba.dds")
public class AppDinamica {
  public static void main(String[] args) {
    SpringApplication.run(AppDinamica.class, args);
  }
}