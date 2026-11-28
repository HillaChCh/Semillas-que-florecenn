package semillasflorecen.modelo;

// usuario del sistema, hereda nombre y telefono de Persona
public class Usuario extends Persona {

    private int id;
    private String datoAdicional;
    private String correo;
    // la clave se guarda como hash, nunca la contrasena real
    private String clave;
    private String salt;
    private Rol rol = Rol.USUARIO;
    private boolean activo = true;
    private String preguntaSeguridad;
    // la respuesta de seguridad tambien se guarda con hash
    private String respuestaSeguridad;
    private String respuestaSalt;

    public Usuario() {
    }

    public Usuario(String nombre, String telefono, String datoAdicional, String correo) {
        super(nombre, telefono);
        this.datoAdicional = datoAdicional;
        this.correo = correo;
    }

    @Override
    // se muestra el nombre con el rol
    public String getDescripcion() {
        return nombre + " (" + rol + ")";
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getDatoAdicional() {
        return datoAdicional;
    }

    public void setDatoAdicional(String datoAdicional) {
        this.datoAdicional = datoAdicional;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public String getClave() {
        return clave;
    }

    public void setClave(String clave) {
        this.clave = clave;
    }

    public String getSalt() {
        return salt;
    }

    public void setSalt(String salt) {
        this.salt = salt;
    }

    public Rol getRol() {
        return rol;
    }

    public void setRol(Rol rol) {
        this.rol = rol;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    public String getPreguntaSeguridad() {
        return preguntaSeguridad;
    }

    public void setPreguntaSeguridad(String preguntaSeguridad) {
        this.preguntaSeguridad = preguntaSeguridad;
    }

    public String getRespuestaSeguridad() {
        return respuestaSeguridad;
    }

    public void setRespuestaSeguridad(String respuestaSeguridad) {
        this.respuestaSeguridad = respuestaSeguridad;
    }

    public String getRespuestaSalt() {
        return respuestaSalt;
    }

    public void setRespuestaSalt(String respuestaSalt) {
        this.respuestaSalt = respuestaSalt;
    }
}
