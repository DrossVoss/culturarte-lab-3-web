
package clienteWS;

import jakarta.xml.bind.annotation.XmlEnum;
import jakarta.xml.bind.annotation.XmlType;


/**
 * <p>Clase Java para estadoPropuestaDTO.
 * 
 * <p>El siguiente fragmento de esquema especifica el contenido que se espera que haya en esta clase.
 * <pre>{@code
 * <simpleType name="estadoPropuestaDTO">
 *   <restriction base="{http://www.w3.org/2001/XMLSchema}string">
 *     <enumeration value="INGRESADA"/>
 *     <enumeration value="PUBLICADA"/>
 *     <enumeration value="EN_FINANCIACION"/>
 *     <enumeration value="FINANCIADA"/>
 *     <enumeration value="NO_FINANCIADA"/>
 *     <enumeration value="CANCELADA"/>
 *   </restriction>
 * </simpleType>
 * }</pre>
 * 
 */
@XmlType(name = "estadoPropuestaDTO")
@XmlEnum
public enum EstadoPropuestaDTO {

    INGRESADA,
    PUBLICADA,
    EN_FINANCIACION,
    FINANCIADA,
    NO_FINANCIADA,
    CANCELADA;

    public String value() {
        return name();
    }

    public static EstadoPropuestaDTO fromValue(String v) {
        return valueOf(v);
    }

}
