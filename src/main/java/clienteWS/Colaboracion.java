
package clienteWS;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlType;


/**
 * <p>Clase Java para colaboracion complex type.
 * 
 * <p>El siguiente fragmento de esquema especifica el contenido que se espera que haya en esta clase.
 * 
 * <pre>{@code
 * <complexType name="colaboracion">
 *   <complexContent>
 *     <restriction base="{http://www.w3.org/2001/XMLSchema}anyType">
 *       <sequence>
 *         <element name="id" type="{http://www.w3.org/2001/XMLSchema}int"/>
 *         <element name="pagada" type="{http://www.w3.org/2001/XMLSchema}boolean"/>
 *         <element name="pago" type="{http://WebServices/}pago" minOccurs="0"/>
 *       </sequence>
 *     </restriction>
 *   </complexContent>
 * </complexType>
 * }</pre>
 * 
 * 
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "colaboracion", propOrder = {
    "id",
    "pagada",
    "pago"
})
public class Colaboracion {

    protected int id;
    protected boolean pagada;
    protected Pago pago;

    /**
     * Obtiene el valor de la propiedad id.
     * 
     */
    public int getId() {
        return id;
    }

    /**
     * Define el valor de la propiedad id.
     * 
     */
    public void setId(int value) {
        this.id = value;
    }

    /**
     * Obtiene el valor de la propiedad pagada.
     * 
     */
    public boolean isPagada() {
        return pagada;
    }

    /**
     * Define el valor de la propiedad pagada.
     * 
     */
    public void setPagada(boolean value) {
        this.pagada = value;
    }

    /**
     * Obtiene el valor de la propiedad pago.
     * 
     * @return
     *     possible object is
     *     {@link Pago }
     *     
     */
    public Pago getPago() {
        return pago;
    }

    /**
     * Define el valor de la propiedad pago.
     * 
     * @param value
     *     allowed object is
     *     {@link Pago }
     *     
     */
    public void setPago(Pago value) {
        this.pago = value;
    }

}
