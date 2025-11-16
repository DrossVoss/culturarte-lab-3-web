
package clienteWS;

import javax.xml.datatype.XMLGregorianCalendar;
import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlSchemaType;
import jakarta.xml.bind.annotation.XmlType;


/**
 * <p>Clase Java para colaboracionDTO complex type.
 * 
 * <p>El siguiente fragmento de esquema especifica el contenido que se espera que haya en esta clase.
 * 
 * <pre>{@code
 * <complexType name="colaboracionDTO">
 *   <complexContent>
 *     <restriction base="{http://www.w3.org/2001/XMLSchema}anyType">
 *       <sequence>
 *         <element name="colaboradorNickname" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         <element name="fecha" type="{http://www.w3.org/2001/XMLSchema}dateTime" minOccurs="0"/>
 *         <element name="id" type="{http://www.w3.org/2001/XMLSchema}int"/>
 *         <element name="montoAportado" type="{http://www.w3.org/2001/XMLSchema}float"/>
 *         <element name="pagada" type="{http://www.w3.org/2001/XMLSchema}boolean"/>
 *         <element name="pago" type="{http://WebServices/}pagoDTO" minOccurs="0"/>
 *         <element name="propuestaTitulo" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         <element name="tipoRetorno" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *       </sequence>
 *     </restriction>
 *   </complexContent>
 * </complexType>
 * }</pre>
 * 
 * 
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "colaboracionDTO", propOrder = {
    "colaboradorNickname",
    "fecha",
    "id",
    "montoAportado",
    "pagada",
    "pago",
    "propuestaTitulo",
    "tipoRetorno"
})
public class ColaboracionDTO {

    protected String colaboradorNickname;
    @XmlSchemaType(name = "dateTime")
    protected XMLGregorianCalendar fecha;
    protected int id;
    protected float montoAportado;
    protected boolean pagada;
    protected PagoDTO pago;
    protected String propuestaTitulo;
    protected String tipoRetorno;

    /**
     * Obtiene el valor de la propiedad colaboradorNickname.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getColaboradorNickname() {
        return colaboradorNickname;
    }

    /**
     * Define el valor de la propiedad colaboradorNickname.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setColaboradorNickname(String value) {
        this.colaboradorNickname = value;
    }

    /**
     * Obtiene el valor de la propiedad fecha.
     * 
     * @return
     *     possible object is
     *     {@link XMLGregorianCalendar }
     *     
     */
    public XMLGregorianCalendar getFecha() {
        return fecha;
    }

    /**
     * Define el valor de la propiedad fecha.
     * 
     * @param value
     *     allowed object is
     *     {@link XMLGregorianCalendar }
     *     
     */
    public void setFecha(XMLGregorianCalendar value) {
        this.fecha = value;
    }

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
     * Obtiene el valor de la propiedad montoAportado.
     * 
     */
    public float getMontoAportado() {
        return montoAportado;
    }

    /**
     * Define el valor de la propiedad montoAportado.
     * 
     */
    public void setMontoAportado(float value) {
        this.montoAportado = value;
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
     *     {@link PagoDTO }
     *     
     */
    public PagoDTO getPago() {
        return pago;
    }

    /**
     * Define el valor de la propiedad pago.
     * 
     * @param value
     *     allowed object is
     *     {@link PagoDTO }
     *     
     */
    public void setPago(PagoDTO value) {
        this.pago = value;
    }

    /**
     * Obtiene el valor de la propiedad propuestaTitulo.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getPropuestaTitulo() {
        return propuestaTitulo;
    }

    /**
     * Define el valor de la propiedad propuestaTitulo.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setPropuestaTitulo(String value) {
        this.propuestaTitulo = value;
    }

    /**
     * Obtiene el valor de la propiedad tipoRetorno.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getTipoRetorno() {
        return tipoRetorno;
    }

    /**
     * Define el valor de la propiedad tipoRetorno.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setTipoRetorno(String value) {
        this.tipoRetorno = value;
    }

}
