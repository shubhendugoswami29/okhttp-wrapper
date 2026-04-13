package com.example.okhttpwrapper.serializer;

import com.example.okhttpwrapper.exception.SerializationException;

/**
 * Interface for JSON serialization and deserialization.
 *
 * @param <T> the type of the serializer implementation
 */
public interface JsonSerializer {
    /**
     * Serialize an object to JSON string.
     *
     * @param obj the object to serialize
     * @return the JSON string
     * @throws SerializationException if serialization fails
     */
    String toJson(Object obj) throws SerializationException;

    /**
     * Deserialize a JSON string to an object of the specified type.
     *
     * @param json the JSON string
     * @param clazz the target class
     * @param <T> the type parameter
     * @return the deserialized object
     * @throws SerializationException if deserialization fails
     */
    <T> T fromJson(String json, Class<T> clazz) throws SerializationException;
}
