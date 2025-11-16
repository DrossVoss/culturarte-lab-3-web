
package clienteWS;

import java.util.ArrayList;
import java.util.List;
import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlType;


/**
 * <p>Clase Java para proponenteDTO complex type.
 * 
 * <p>El siguiente fragmento de esquema especifica el contenido que se espera que haya en esta clase.
 * 
 * <pre>{@code
 * <complexType name="proponenteDTO">
 *   <complexContent>
 *     <extension base="{http://WebServices/}usuarioDTO">
 *       <sequence>
 *         <element name="biografia" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         <element name="direccion" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         <element name="linkSitio" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         <element name="propuestas" type="{http://WebServices/}propuestaDTO" maxOccurs="unbounded" minOccurs="0"/>
 *       </sequence>
 *     </extension>
 *   </complexContent>
 * </complexType>
 * }</pre>
 * 
 * 
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "proponenteDTO", propOrder = {
    "biografia",
    "direccion",
    "linkSitio",
    "propuestas"
})
public class ProponenteDTO
    extends UsuarioDTO
{

    protected String biografia;
    protected String direccion;
    protected String linkSitio;
    @XmlElement(nillable = true)
    protected List<PropuestaDTO> propuestas;

    /**
     * Obtiene el valor de la propiedad biografia.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getBiografia() {
        return biografia;
    }

    /**
     * Define el valor de la propiedad biografia.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setBiografia(String value) {
        this.biografia = value;
    }

    /**
     * Obtiene el valor de la propiedad direccion.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getDireccion() {
        return direccion;
    }

    /**
     * Define el valor de la propiedad direccion.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setDireccion(String value) {
        this.direccion = value;
    }

    /**
     * Obtiene el valor de la propiedad linkSitio.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getLinkSitio() {
        return linkSitio;
    }

    /**
     * Define el valor de la propiedad linkSitio.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setLinkSitio(String value) {
        this.linkSitio = value;
    }

    /**
     * Gets the value of the propuestas property.
     * 
     * <p>
     * This accessor method returns a reference to the live list,
     * not a snapshot. Therefore any modification you make to the
     * returned list will be present inside the Jakarta XML Binding object.
     * This is why there is not a {@code set} method for the propuestas property.
     * 
     * <p>
     * For example, to add a new item, do as follows:
     * <pre>
     *    getPropuestas().add(newItem);
     * </pre>
     * 
     * 
     * <p>
     * Objects of the following type(s) are allowed in the list
     * {@link PropuestaDTO }
     * 
     * 
     * @return
     *     The value of the propuestas property.
     */
    public List<PropuestaDTO> getPropuestas() {
        if (propuestas == null) {
            propuestas = new ArrayList<>();
        }
        return this.propuestas;
    }

}
