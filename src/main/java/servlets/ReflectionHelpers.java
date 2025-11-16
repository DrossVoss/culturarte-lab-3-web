package servlets;

import java.lang.reflect.Method;
import clienteWS.PropuestaDTO;
import clienteWS.IctrlServicio;

/**
 * Métodos utility por reflexión para extraer email/nombre/nickname de PropuestaDTO y para intentar obtener
 * email de usuario vía el stub IctrlServicio.
 */
public class ReflectionHelpers {

    public static String tryExtractEmailFromPropuestaDTO(PropuestaDTO dto) {
        if (dto == null) return null;
        String[] attemptMethods = {
            "getProponentEmail", "getProponenteEmail", "getEmailProponente",
            "getProponenteObjEmail", "getProponenteObj", "getProponente"
        };
        for (String mname : attemptMethods) {
            try {
                Method m = dto.getClass().getMethod(mname);
                Object val = m.invoke(dto);
                if (val == null) continue;
                if (val instanceof String) {
                    String s = (String) val;
                    if (s.contains("@")) return s;
                } else {
                    try {
                        Method ge = val.getClass().getMethod("getEmail");
                        Object email = ge.invoke(val);
                        if (email instanceof String && ((String) email).contains("@")) return (String) email;
                    } catch (NoSuchMethodException ignored) {}
                }
            } catch (NoSuchMethodException | IllegalAccessException | java.lang.reflect.InvocationTargetException ex) {
                // ignore and try next
            }
        }
        return null;
    }

    public static String tryExtractProponenteNameFromPropuestaDTO(PropuestaDTO dto) {
        if (dto == null) return null;
        String[] attempt = {"getProponenteName","getProponenteFullName","getProponenteNombre","getProponente","getProponent","getOwner","getCreator"};
        for (String name : attempt) {
            try {
                Method m = dto.getClass().getMethod(name);
                Object val = m.invoke(dto);
                if (val == null) continue;
                if (val instanceof String) return (String) val;
                try {
                    Method gm = val.getClass().getMethod("getName");
                    Object on = gm.invoke(val);
                    if (on instanceof String) return (String) on;
                } catch (NoSuchMethodException ignored) {}
                try {
                    Method gm = val.getClass().getMethod("getFullName");
                    Object on = gm.invoke(val);
                    if (on instanceof String) return (String) on;
                } catch (NoSuchMethodException ignored) {}
            } catch (Exception ex) {
                // ignore
            }
        }
        return null;
    }

    // Intenta extraer un nickname (String) del proponente desde PropuestaDTO (para lookup en la tabla usuario)
    public static String tryExtractProponenteNicknameFromPropuestaDTO(PropuestaDTO dto) {
        if (dto == null) return null;
        String[] candidates = {"getProponenteNickname","getProponente","getProponent","getCreatorNickname","getOwnerNickname"};
        for (String name : candidates) {
            try {
                Method m = dto.getClass().getMethod(name);
                Object val = m.invoke(dto);
                if (val == null) continue;
                if (val instanceof String) {
                    // si devuelve algo que no es email lo consideramos nickname
                    String s = (String) val;
                    if (!s.contains("@")) return s;
                } else {
                    try {
                        Method nick = val.getClass().getMethod("getNickname");
                        Object on = nick.invoke(val);
                        if (on instanceof String) return (String) on;
                    } catch (NoSuchMethodException ignored) {}
                }
            } catch (Exception ex) {
                // ignore
            }
        }
        return null;
    }

    public static String tryExtractUserEmailByNickname(IctrlServicio port, String nickname) {
        if (port == null || nickname == null) return null;
        String[] candidateMethods = {
            "buscoUsuarioDTO", "getUsuarioDTO", "obtenerUsuario", "buscarUsuario", "buscoColaboradorDTO", "buscoUsuario"
        };
        for (String mname : candidateMethods) {
            try {
                Method m = port.getClass().getMethod(mname, String.class);
                Object userDto = m.invoke(port, nickname);
                if (userDto == null) continue;
                try {
                    Method ge = userDto.getClass().getMethod("getEmail");
                    Object emailObj = ge.invoke(userDto);
                    if (emailObj instanceof String) return (String) emailObj;
                } catch (NoSuchMethodException nsme) {
                    if (userDto instanceof String && ((String) userDto).contains("@")) return (String) userDto;
                }
            } catch (NoSuchMethodException | IllegalAccessException | java.lang.reflect.InvocationTargetException ex) {
                // continue trying other method names
            }
        }
        return null;
    }
}
