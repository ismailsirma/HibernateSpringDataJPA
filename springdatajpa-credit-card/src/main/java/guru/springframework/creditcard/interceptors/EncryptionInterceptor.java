package guru.springframework.creditcard.interceptors;

import guru.springframework.creditcard.config.EncryptedString;
import guru.springframework.creditcard.services.EncryptionService;
import org.hibernate.Interceptor;
import org.hibernate.type.Type;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Component
public class EncryptionInterceptor implements Interceptor {

    private final EncryptionService encryptionService;

    public EncryptionInterceptor(EncryptionService encryptionService) {
        this.encryptionService = encryptionService;
    }

    @Override
    public boolean onLoad(Object entity, Object id, Object[] state, String[] propertyNames, Type[] types) {
        System.out.println("interceptor onLoad");
        return processFields(entity, state, propertyNames, "onLoad");
    }

    @Override
    public boolean onFlushDirty(Object entity, Object id, Object[] currentState, Object[] previousState, String[] propertyNames, Type[] types) {
        System.out.println("interceptor onFlushDirty");

        return processFields(entity, currentState, propertyNames, "onFlushDirty");
    }

    @Override
    public boolean onPersist(Object entity, Object id, Object[] state, String[] propertyNames, Type[] types) {
        System.out.println("interceptor onPersist");
        return processFields(entity, state, propertyNames, "onPersist");
    }

    private boolean processFields(Object entity, Object[] state, String[] propertyNames, String type) {
        List<String> annotatedFields = getAnnotationFields(entity);

        for (String field : annotatedFields) {
            for (int i  = 0; i < propertyNames.length; i++) {
                if (propertyNames[i].equals(field)) {
                    if (StringUtils.hasText(state[i].toString())) {
                        if ("onPersist".equals(type) || "onFlushDirty".equals(type)) {
                            state[i] = encryptionService.encrypt(state[i].toString());
                            return true; // tells Hibernate: yes, I changed the state array, flush it
                        } else if ("onLoad".equals(type)) {
                            state[i] = encryptionService.decrypt(state[i].toString());
                            return true; // tells Hibernate: yes, I changed the state array, flush it
                        }
                    }
                }
            }
        }

        return false;
    }

    private List<String> getAnnotationFields(Object entity) {

        List<String> annotatedFields = new ArrayList<>();

        for (Field field : entity.getClass().getDeclaredFields()) {
            if (!Objects.isNull(field.getAnnotation(EncryptedString.class))) {
                annotatedFields.add(field.getName());
            }
        }
        return annotatedFields;
    }
}
