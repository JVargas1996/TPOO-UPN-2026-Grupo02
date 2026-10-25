package app;

/**
 * Clase Circulo - Implementación según Diapositiva 22 y 23 (Semana 2 TPOO)
 * Demuestra Encapsulamiento, modificadores de acceso y validación en setters.
 */
public class Circulo {
    public static final float PI = 3.14159f;
    private float radio;

    // Constructor por defecto
    public Circulo() {
        this.radio = 0.0f;
    }

    // Constructor con parámetros y validación
    public Circulo(float radio) {
        setRadio(radio);
    }

    // Getter consultor
    public float getRadio() {
        return radio;
    }

    // Setter modificador con regla de negocio: el radio nunca puede ser negativo
    public void setRadio(float radio) {
        if (radio < 0) {
            this.radio = 0;
        } else {
            this.radio = radio;
        }
    }

    // Métodos de cálculo de comportamiento
    public float perimetro() {
        return 2 * PI * radio;
    }

    public float area() {
        return PI * radio * radio;
    }

    @Override
    public String toString() {
        return "Circulo [radio=" + radio + ", perimetro=" + perimetro() + ", area=" + area() + "]";
    }
}
