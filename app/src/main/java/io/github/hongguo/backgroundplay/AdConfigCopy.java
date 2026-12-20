package io.github.hongguo.backgroundplay;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
final class AdConfigCopy {
    private AdConfigCopy() {
    }

    static final class Result {
        final String failure;
        final Object value;

        Result(Object obj, String str) {
            this.value = obj;
            this.failure = str;
        }
    }

    static final class Plan {
        private final Node root;
        private final String unavailable;

        private Plan(Node node, String str) {
            this.root = node;
            this.unavailable = str;
        }

        boolean isSupported() {
            return this.root != null;
        }

        String failure() {
            return this.unavailable;
        }

        Result copy(Object obj) {
            if (obj == null) {
                return new Result(null, null);
            }
            if (this.root == null) {
                return new Result(obj, this.unavailable);
            }
            try {
                return new Result(this.root.copy(obj), null);
            } catch (LinkageError | ReflectiveOperationException | RuntimeException e) {
                return new Result(obj, AdConfigCopy.describe(e));
            }
        }
    }

    static Plan shortSeries(Class<?> cls) {
        try {
            return new Plan(new Node(cls, "shortVideoAdEnable", new String[0]), null);
        } catch (LinkageError | ReflectiveOperationException | RuntimeException e) {
            return new Plan(null, describe(e));
        }
    }

    static Plan series(Class<?> cls) {
        try {
            return new Plan(new Node(cls, "enableMultiSeriesFlowAd", new String[0]), null);
        } catch (LinkageError | ReflectiveOperationException | RuntimeException e) {
            return new Plan(null, describe(e));
        }
    }

    static Plan sdk(Class<?> cls, Class<?> cls2, Class<?> cls3, Class<?> cls4, Class<?> cls5) {
        try {
            Node node = new Node(cls3, "shortVideoAdEnable", new String[0]);
            Node node2 = new Node(cls4, "landscapeInsertAdEnable", new String[0]);
            Node node3 = new Node(cls5, "enableMultiSeriesFlowAd", new String[0]);
            Node node4 = new Node(cls2, null, "shortSeriesAdConfig", "shortSeriesLandscapeInsertAdConfig");
            node4.child("shortSeriesAdConfig", node);
            node4.child("shortSeriesLandscapeInsertAdConfig", node2);
            Node node5 = new Node(cls, null, "seriesAdConfig", "adRerankConfig", "cepAdConfig", "adLLMConfig", "sifConfig", "horizontalVideoConfig", "videoParametersConfig", "commonAdConfig");
            node5.child("commonAdConfig", node4);
            node5.child("seriesAdConfig", node3);
            return new Plan(node5, null);
        } catch (LinkageError | ReflectiveOperationException | RuntimeException e) {
            return new Plan(null, describe(e));
        }
    }

    private static final class Child {
        final Field field;
        final Node node;

        Child(Field field, Node node) {
            this.field = field;
            this.node = node;
        }
    }

    private static final class Node {
        final List<Child> children = new ArrayList();
        final Constructor<?> constructor;
        final Field[] constructorFields;
        final Field disabled;
        final Field[] fields;
        final Class<?> type;

        Node(Class<?> cls, String str, String... strArr) throws ReflectiveOperationException {
            if (cls == null || cls.isInterface() || cls.isArray() || cls.isEnum() || Modifier.isAbstract(cls.getModifiers())) {
                throw new IllegalArgumentException("Unsupported DTO type");
            }
            this.type = cls;
            ArrayList arrayList = new ArrayList();
            boolean zIsFinal = false;
            for (Class<?> superclass = cls; superclass != null && superclass != Object.class; superclass = superclass.getSuperclass()) {
                for (Field field : superclass.getDeclaredFields()) {
                    int modifiers = field.getModifiers();
                    if (!Modifier.isStatic(modifiers)) {
                        zIsFinal |= Modifier.isFinal(modifiers);
                        field.setAccessible(true);
                        arrayList.add(field);
                    }
                }
            }
            Field[] fieldArr = (Field[]) arrayList.toArray(new Field[0]);
            this.fields = fieldArr;
            if (zIsFinal) {
                if (strArr.length == 0 || strArr.length != fieldArr.length) {
                    throw new IllegalArgumentException("Unverified immutable DTO constructor");
                }
                this.constructorFields = new Field[strArr.length];
                Class<?>[] clsArr = new Class[strArr.length];
                HashSet hashSet = new HashSet();
                for (int i = 0; i < strArr.length; i++) {
                    Field field2 = cls.getField(strArr[i]);
                    if (Modifier.isStatic(field2.getModifiers()) || !arrayList.contains(field2) || !hashSet.add(field2)) {
                        throw new IllegalArgumentException("Unexpected immutable DTO field");
                    }
                    this.constructorFields[i] = field2;
                    clsArr[i] = field2.getType();
                }
                this.constructor = cls.getConstructor(clsArr);
            } else {
                this.constructorFields = null;
                this.constructor = cls.getDeclaredConstructor(new Class[0]);
            }
            this.constructor.setAccessible(true);
            this.disabled = str != null ? AdConfigCopy.publicField(cls, str, Boolean.TYPE) : null;
        }

        void child(String str, Node node) throws ReflectiveOperationException {
            this.children.add(new Child(AdConfigCopy.publicField(this.type, str, node.type), node));
        }

        Object copy(Object obj) throws ReflectiveOperationException {
            if (obj == null) {
                return null;
            }
            if (obj.getClass() != this.type) {
                throw new IllegalArgumentException("Unexpected DTO runtime type");
            }
            Field[] fieldArr = this.constructorFields;
            int i = 0;
            if (fieldArr != null) {
                Object[] objArr = new Object[fieldArr.length];
                while (true) {
                    Field[] fieldArr2 = this.constructorFields;
                    if (i < fieldArr2.length) {
                        Field field = fieldArr2[i];
                        Object objCopy = field.get(obj);
                        for (Child child : this.children) {
                            if (child.field.equals(field)) {
                                objCopy = child.node.copy(objCopy);
                                break;
                            }
                        }
                        if (field.equals(this.disabled)) {
                            objCopy = Boolean.FALSE;
                        }
                        objArr[i] = objCopy;
                        i++;
                    } else {
                        return this.constructor.newInstance(objArr);
                    }
                }
            } else {
                Object objNewInstance = this.constructor.newInstance(new Object[0]);
                for (Field field2 : this.fields) {
                    field2.set(objNewInstance, field2.get(obj));
                }
                Field field3 = this.disabled;
                if (field3 != null) {
                    field3.setBoolean(objNewInstance, false);
                }
                for (Child child2 : this.children) {
                    child2.field.set(objNewInstance, child2.node.copy(child2.field.get(obj)));
                }
                return objNewInstance;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static Field publicField(Class<?> cls, String str, Class<?> cls2) throws ReflectiveOperationException {
        Field field = cls.getField(str);
        int modifiers = field.getModifiers();
        if (field.getType() != cls2 || Modifier.isStatic(modifiers)) {
            throw new IllegalArgumentException("Unexpected config field signature: " + str);
        }
        field.setAccessible(true);
        return field;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static String describe(Throwable th) {
        return th.getClass().getSimpleName();
    }
}
