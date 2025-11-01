/*
Autor: Bryan Palma
Fecha: 01-11-2025
Descripción: Es el servlet llamado FormularioCedula, el cual lee por metodo Post los datos
del formulario que están en index.html, toma el valor de la cédula y lo envia como String al
metodo de verificación de cédula que regresa true o false segun sea el caso, y segun eso el programa
mostrará si la cedula es valida o no y el resto de datos.
 */

package servlet;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.time.Period;

@WebServlet("/servletFormularioCedula")
public class FormularioCedula extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("text/html;charset=UTF-8");
        PrintWriter out = resp.getWriter();

        // Obtener datos del formulario por HttpRequest
        String nombre = req.getParameter("nombre");
        String apellido = req.getParameter("apellido");
        String cedula = req.getParameter("cedula");
        String carrera = req.getParameter("carrera");
        String fechaNacimientoStr = req.getParameter("fechaNacimiento");

        // Validar cédula ecuatoriana
        boolean cedulaValida = validacionCedula(cedula);

        // Calcular edad con ayuda de la libreria "time" de JAVA
        LocalDate fechaNacimiento = LocalDate.parse(fechaNacimientoStr);
        LocalDate fechaActual = LocalDate.now();
        Period edad = Period.between(fechaNacimiento, fechaActual);

        // Generar respuesta HTML
        out.println("<!DOCTYPE html>");
        out.println("<html>");
        out.println("<head>");
        out.println("<title>Resultado del Formulario</title>");
        out.println("</head>");
        out.println("<body>");
        out.println("<h1>Resultados del Formulario</h1>");
        out.println("<p><strong>Nombre:</strong> " + nombre + " " + apellido + "</p>");
        out.println("<p><strong>Cédula:</strong> " + cedula + "</p>");
        if (cedulaValida) {
            out.println("<p style='font-weight: bold; color: green;'>Cédula válida</p>");
        } else {
            out.println("<p style='font-weight: bold; color: red;'>Cédula no válida</p>");
        }
        out.println("<p><strong>Carrera:</strong>" + carrera + "</p>");
        out.println("<p><strong>Fecha de nacimiento:</strong> " + fechaNacimiento + "</p>");
        out.println("<p><strong>Edad:</strong>" + edad.getYears() + " años, " + edad.getMonths() + " meses y " + edad.getDays() + " días.</p>");
        out.println("</body>");
        out.println("</html>");
    }

    //Metodo para verificar la cédula ecuatoriana
    private boolean validacionCedula(String cedula) {
        if (cedula == null || cedula.length() != 10) {
            return false;
        }
        try {
            //Primera comprobación para ver si la cedula inicia con numeros entre 1 a 24 que
            //que corresponde a las pronvicias del Ecuador
            int primerDigito = Integer.parseInt(cedula.substring(0, 2));
            if (primerDigito < 1 || primerDigito > 24) {
                return false;
            }
            //Comprobación que el tercer dígito sea mayor a 6
            int tercerDigito = Integer.parseInt(cedula.substring(2, 3));
            if (tercerDigito >= 6) {
                return false;
            }
            //Comprobación del último dígito mediante el algoritmo predefinido usando el modulo 10
            //Coeficientes predefinidos
            int[] coeficientes = {2, 1, 2, 1, 2, 1, 2, 1, 2};
            int suma = 0;
            //Se realiza la multiplicación de los digitos de la cedula por los coeficientes
            for (int i = 0; i < 9; i++) {
                int valor = Character.getNumericValue(cedula.charAt(i)) * coeficientes[i];
                //Si el valor de la multiplicacion es mayor a 10, se le resta "9" y es el nuevo valor
                if (valor >= 10) valor -= 9;
                suma += valor;
            }

            int digitoVerificador = Character.getNumericValue(cedula.charAt(9));

            //Calculo de la decena superior por modulo 10
            int decenaSuperior = suma - (suma % 10) + 10;

            int digitoCalculado = decenaSuperior - suma;

            //Si el resultado de la resta es igual a 10 el digito resultante sera 0
            if (digitoCalculado == 10) {
                digitoCalculado = 0;
            }

            //Si el digito Calculado es igual al digito Verificador se regresara true
            return digitoCalculado == digitoVerificador;
        } catch (NumberFormatException e) {
            return false;
        }
    }
}



