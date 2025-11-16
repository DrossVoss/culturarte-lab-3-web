
package clienteWS;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlType;


/**
 * <p>Clase Java para pago complex type.
 * 
 * <p>El siguiente fragmento de esquema especifica el contenido que se espera que haya en esta clase.
 * 
 * <pre>{@code
 * <complexType name="pago">
 *   <complexContent>
 *     <restriction base="{http://www.w3.org/2001/XMLSchema}anyType">
 *       <sequence>
 *         <element name="colaboracion" type="{http://WebServices/}colaboracion" minOccurs="0"/>
 *       </sequence>
 *     </restriction>
 *   </complexContent>
 * </complexType>
 * }</pre>
 * 
 * 
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "pago", propOrder = {
    "colaboracion"
})
public class Pago {

    protected Colaboracion colaboracion;

    /**
     * Obtiene el valor de la propiedad colaboracion.
     * 
     * @return
     *     possible object is
     *     {@link Colaboracion }
     *     
     */
    public Colaboracion getColaboracion() {
        return colaboracion;
    }

    /**
     * Define el valor de la propiedad colaboracion.
     * 
     * @param value
     *     allowed object is
     *     {@link Colaboracion }
     *     
     */
    public void setColaboracion(Colaboracion value) {
        this.colaboracion = value;
    }

}
