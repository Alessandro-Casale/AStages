package com.alessandro.astages.api.restriction;

import com.alessandro.astages.api.exception.SetAttributeNotSupported;
import com.alessandro.astages.api.nullability.NotNullParamsAndMethodsReturn;
import com.alessandro.astages.api.nullability.Nullable;
import com.alessandro.astages.api.store.ARestrictionResult;
import com.alessandro.astages.api.store.Attribute;
import com.alessandro.astages.api.store.container.AStore;
import com.alessandro.astages.api.store.container.AttributeStore;
import com.alessandro.astages.engine.AClientRestrictionManager;
import net.minecraft.network.chat.Component;

import java.util.Objects;
import java.util.function.Function;

@SuppressWarnings("unchecked")
@NotNullParamsAndMethodsReturn
public abstract class AClientRestriction<R extends AClientRestriction<R, U, V>, U, V> implements ACommonRestriction<V>, AStore<R>, Comparable<R> {
    private final String id;
    private final String stage;
    private int priority;

    private final AttributeStore attributes;

    public AClientRestriction(String id, String stage, int priority) {
        this.id = id;
        this.stage = stage;
        this.priority = priority;
        this.attributes = allowedAttributes();
    }

    @Override
    public <T> T get(Attribute<T> attribute) {
        checkAttribute(attribute);

        return attributes.getAttribute(attribute);
    }

    public <T> Component getMessage(Attribute<Function<T, Component>> attribute, T value) {
        var message = attributes.getAttribute(attribute);

        return message.apply(value);
    }

    @Override
    public <T> R set(Attribute<T> attribute, T value) {
        checkAttribute(attribute);
        attributes.setAttribute(attribute, value);

        return (R) this;
    }

    @Override
    public AttributeStore allowedAttributes() {
        return AttributeStore.compose()
            .withPlugin(AClientRestrictionManager.ATTACHED_ATTRIBUTES, AClientRestriction.class)
            .build();
    }

    @Override
    public void checkAttribute(Attribute<?> attribute) throws SetAttributeNotSupported {
        if (!attributes.containsKey(attribute)) {
            throw new SetAttributeNotSupported(attribute);
        }
    }

    public abstract @Nullable R restrict(U object);

    @Override
    public abstract ARestrictionResult isRestricted(V object);

    @Override
    public boolean equals(Object obj) {
        if (!(obj instanceof AClientRestriction<?, ?, ?>)) { return false; }

        return Objects.equals(((AClientRestriction<?, ?, ?>) obj).id, this.id) &&
            Objects.equals(((AClientRestriction<?, ?, ?>) obj).stage, this.stage);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, stage);
    }

    @Override
    public int compareTo(R that) {
        if (this.priority == that.getPriority()) {
            return this.id.compareTo(that.getId());
        }

        return -Integer.compare(this.priority, that.getPriority()); // Ascending order!
    }

    @Override
    public String getId() {
        return id;
    }

    @Override
    public String getStage() {
        return stage;
    }

    @Override
    public int getPriority() {
        return priority;
    }

    public R setPriority(int priority) {
        this.priority = priority;

        return (R) this;
    }

    @Override
    public String toString() {
        return "AClientRestriction{" +
            "id='" + id + '\'' +
            ", stage='" + stage + '\'' +
            ", priority=" + priority +
            '}';
    }
}