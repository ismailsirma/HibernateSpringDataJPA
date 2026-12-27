package guru.springframework.creditcard.interceptors;

import org.hibernate.Interceptor;
import org.hibernate.type.Type;
import org.springframework.stereotype.Component;

@Component
public class EncryptionInterceptor implements Interceptor {


    @Override
    public boolean onLoad(Object entity, Object id, Object[] state, String[] propertyNames, Type[] types) {
        System.out.println("interceptor onLoad");
        return false;
    }

    @Override
    public boolean onFlushDirty(Object entity, Object id, Object[] currentState, Object[] previousState, String[] propertyNames, Type[] types) {
        System.out.println("interceptor onFlushDirty");
        return false;
    }

    @Override
    public boolean onPersist(Object entity, Object id, Object[] state, String[] propertyNames, Type[] types) {
        System.out.println("interceptor onSave");
        return false;
    }
}
