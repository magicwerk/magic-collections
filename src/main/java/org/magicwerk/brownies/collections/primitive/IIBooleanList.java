/*
 * Copyright 2012 by Thomas Mauch
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 * $Id$
 */
package org.magicwerk.brownies.collections.primitive;

import org.magicwerk.brownies.collections.IList;
import org.magicwerk.brownies.collections.GapList;
import java.io.Serializable;
import java.util.AbstractList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;
import java.util.NoSuchElementException;
import java.util.RandomAccess;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.UnaryOperator;

/**
 * Class {@link IIBooleanList} is the abstract class which offers all interfaces implemented by ArrayList.
 * It also offers additional methods which are then available in all implementations of {@link GapList} and {@link BigList}.
 *
 * @author Thomas Mauch
 *
 * @param  type of elements stored in the list
 * @see	    java.util.List
 * @see	    java.util.Deque
 * @see	    java.util.ArrayList
 * @see	    java.util.LinkedList
 */
public abstract interface IIBooleanList extends IBooleanListable, IPrimitiveList {

    /**
     * Returns a modifiable shallow copy of this list.
     * The new list will contain the same elements as the source list, i.e. the elements themselves are not copied.
     * The capacity of the list will be set to the number of elements, i.e. size and capacity are equal.
     * This returned list will be modifiable, i.e. a read-only list will be copied and be modifiable again.
     * Use {@link #clone} if a read-only list should not be copied.
     *
     * @return a modifiable copy of this list
     */
    public abstract IIBooleanList copy();

    /**
     * Returns a shallow clone of this list.
     * The new list will contain the same elements as the source list, i.e. the elements themselves are not copied.
     * The capacity of the list will be set to the number of elements, i.e. size and capacity are equal.
     * If the list is read-only, the same list is returned without change.
     * Use {@link #copy} to get a modifiable list in any case.
     *
     * @return a clone of this list
     */
    public IIBooleanList clone();

    /**
     * Returns a copy this list but without elements.
     * The new list will have the same type as this list.
     *
     * @return  an empty copy of this list
     */
    public IIBooleanList crop();

    /**
     * Returns true if this list is either unmodifiable or immutable, false otherwise.
     */
    public abstract boolean isReadOnly();

    // Naming as in java.util.Collections#unmodifiableList
    public abstract IIBooleanList unmodifiableList();

    /**
     * Returns an immutable copy of this list.
     * The returned list is independent from the original list, i.e. changes done later are not seen.
     * Attempts to modify the returned list, whether direct or via its iterator, result in an UnsupportedOperationException.
     * If this list is already immutable, it is returned unchanged.
     * See {@link #unmodifiableList} to get unmodifiable view of a list.
     *
     * @return an immutable copy of the specified list
     */
    public abstract IIBooleanList immutableList();

    public void clear();

    /**
     * Resizes the list so it will afterwards have a size of <code>len</code>.
     * If the list must grow, the specified element <code>elem</code> will be used for filling.
     *
     * @param len  	new size of list
     * @param elem 	element which will be used for extending the list
     * @throws 	 	IndexOutOfBoundsException if the range is invalid
     */
    public void resize(int len, boolean elem);

    // Do not remove - needed for generating primitive classes
    abstract public int size();

    /**
     * Returns capacity of this list.
     * Note that two lists are considered equal even if they have a distinct capacity.
     * Also the capacity can be changed by operations like clone() etc.
     *
     * @return capacity of this list
     */
    abstract public int capacity();

    public boolean get(int index);

    public boolean set(int index, boolean elem);

    /**
     * Sets or adds the element.
     * If the index is smaller than the size of the list, the existing element is replaced.
     * If the index equals the size of the list, the element is added.
     *
     * @param index	index where element will be placed
     * @param elem	element to put
     * @return		old element if an element was replaced, null if the element was added
     * @throws IndexOutOfBoundsException if the index is out of range (<tt>index &lt; 0 || index &gt; size()</tt>)
     */
    public boolean put(int index, boolean elem);

    public boolean add(boolean elem);

    /**
     * Inserts the specified element at the specified position in this list.
     * Shifts the element currently at that position (if any) and any subsequent elements to the right (adds one to their indices).
     *
     * @param index index at which the specified element is to be inserted
     * @param elem element to be inserted
     * @throws IndexOutOfBoundsException {@inheritDoc}
     */
    public void add(int index, boolean elem);

    public boolean remove(int index);

    // Note: Provide this method to make transition from ArrayList as smooth as possible
    public void ensureCapacity(int minCapacity);

    // Note: Provide this method to make transition from ArrayList as smooth as possible
    abstract public void trimToSize();

    public boolean equals(Object obj);

    public int hashCode();

    public String toString();

    public boolean isEmpty();

    public int count(boolean elem);

    public int countIf(Predicate<Boolean> predicate);

    public boolean getSingle();

    public boolean getSingleOrNull();

    /**
     * Returns all elements in the list equal to the specified element.
     *
     * @param elem	element to look for
     * @return		all elements in the list equal to the specified element
     */
    public IIBooleanList getAll(boolean elem);

    /**
     * Get first element in the list which matches the predicate.
     *
     * @param predicate a predicate which returns {@code true} for elements to be selected
     * @return 			first element matching the predicate, null otherwise
     */
    public boolean getIf(Predicate<Boolean> predicate);

    /**
     * Returns set with distinct elements in the list.
     *
     * @return		set with distinct elements in the list
     */
    public Set<Boolean> getDistinct();

    /**
     * Returns iterator for distinct elements in the list.
     *
     * @return		iterator for distinct elements in the list
     */
    public Iterator iteratorDistinct();

    /**
     * Returns count of distinct elements in the list.
     *
     * @return		count of distinct elements in the list
     */
    public int countDistinct();

    public <R> IList<R> map(Function<Boolean, R> func);

    public <R, C extends Collection<R>> IList<R> flatMap(Function<Boolean, C> func);

    public <R> IList<R> mapFilter(Function<Boolean, R> func, Predicate<R> filter);

    public <R> IList<R> filterMap(Predicate<Boolean> filter, Function<Boolean, R> func);

    /**
     * Change the list by applying the specified operator to all elements.
     *
     * @param op	transforming operator
     */
    public void transform(UnaryOperator<Boolean> op);

    /**
     * Create a new list by applying the specified filter to all elements.
     * Only element which are allowed by the predicate are copied to the new list.
     *
     * @param predicate	predicate used for filtering
     * @return			created list
     */
    public IIBooleanList filter(Predicate<Boolean> predicate);

    /**
     * Retains all elements in the list which match the predicate.
     *
     * @param predicate a predicate which returns {@code true} for elements to be retained
     * @return 			{@code true} if the list was changed
     */
    public boolean retainIf(Predicate<Boolean> predicate);

    /**
     * Removes all elements in the list which match the predicate.
     *
     * @param predicate a predicate which returns {@code true} for elements to be removed
     * @return 			{@code true} if the list was changed
     */
    public boolean removeIf(Predicate<Boolean> predicate);

    /**
     * Removes and returns all elements in the list which match the predicate.
     *
     * @param predicate	predicate
     * @return			elements which have been removed from the list
     */
    public IIBooleanList extractIf(Predicate<Boolean> predicate);

    public int indexOf(boolean elem);

    /**
     * Returns the index of the first occurrence of the specified element in this list,
     * starting the search at the specified position. If the element is not found, -1 is returned.
     *
     * @param elem			element to search for
     * @param fromIndex		start index for search
     * @return				the index of the first occurrence of the specified element in this list that is greater than or equal to fromIndex,
     * 						or -1 if this list does not contain the element
     * @see #indexOf(Object)
     */
    public int indexOf(boolean elem, int fromIndex);

    /**
     * Returns the index of the first element which matches the specified predicate in this list.
     * If no such element is not found, -1 is returned.
     *
     * @param predicate		predicate used to search for the element
     * @return				the index of the first element which matches the specified predicate,
     * 						or -1 if not found
     * @see #indexOf(Object)
     */
    public int indexOfIf(Predicate<Boolean> predicate);

    /**
     * Returns the index of the first element which matches the specified predicate in this list,
     * starting the search at the specified position. If no such element is not found, -1 is returned.
     *
     * @param predicate		predicate used to search for the element
     * @return				the index of the first element which matches the specified predicate,
     * 						or -1 if not found
     * @see #indexOf(Object)
     */
    public int indexOfIf(Predicate<Boolean> predicate, int fromIndex);

    public int lastIndexOf(boolean elem);

    /**
     * Returns the index of the last occurrence of the specified element in this list,
     * starting the search at the specified position. If the element is not found, -1 is returned.
     *
     * @param elem			element to search for
     * @param fromIndex		start index for search
     * @return				the index of the last occurrence of the specified element in this list that is less than or equal to fromIndex,
     * 						or -1 if this list does not contain the element
     * @see #lastIndexOf(Object)
     */
    public int lastIndexOf(boolean elem, int fromIndex);

    /**
     * Returns the index of the last element which matches the specified predicate in this list.
     * If no such element is not found, -1 is returned.
     *
     * @param predicate		predicate used to search for the element
     * @return				the index of the last element which matches the specified predicate,
     * 						or -1 if not found
     * @see #lastIndexOf(Object)
     */
    public int lastIndexOfIf(Predicate<Boolean> predicate);

    /**
     * Returns the index of the last occurrence of the specified element in this list,
     * starting the search at the specified position. If the element is not found, -1 is returned.
     *
     * @param predicate		predicate used to search for the element
     * @param fromIndex		start index for search
     * @return				the index of the last occurrence of the specified element in this list that is less than or equal to fromIndex,
     * 						or -1 if this list does not contain the element
     * @see #lastIndexOf(Object)
     */
    public int lastIndexOfIf(Predicate<Boolean> predicate, int fromIndex);

    public boolean removeElem(boolean elem);

    public boolean contains(boolean elem);

    /**
     * Determines whether the list contains a matching element.
     *
     * @param predicate		predicate used to search element
     * @return				true if the list contains a matching element, false otherwise
     */
    public boolean containsIf(Predicate<Boolean> predicate);

    // CopyOnWriteArrayList contains methods addIfAbsent() and addAllAbsent()
    public boolean addIfAbsent(boolean elem);

    /**
     * Returns true if any of the elements of the specified collection is contained in the list.
     *
     * @param coll collection with elements to be contained
     * @return     true if any element is contained, false otherwise
     */
    public boolean containsAny(Collection<Boolean> coll);

    public boolean containsAll(Collection<Boolean> coll);

    /**
     * Removes all equal elements.
     *
     * @param elem	element
     * @return		removed equal elements (never null)
     */
    public IIBooleanList removeAll(boolean elem);

    public boolean removeAll(Collection<Boolean> coll);

    /**
     * @see #removeAll(Collection)
     */
    public boolean removeAll(IIBooleanList list);

    public boolean retainAll(Collection<Boolean> coll);

    /**
     * @see #retainAll(Collection)
     */
    public boolean retainAll(IIBooleanList list);

    public boolean[] toArray();

    public boolean[] toArray(boolean[] array);

    /**
     * Returns an array containing the elements in this list.
     *
     * @param clazz	class for array elements
     * @return		array containing the specified elements
     */
    public boolean[] toArray(Class clazz);

    /**
     * Returns an array containing the specified elements in this list.
     * @see List#toArray()
     *
     * @param index	index of first element to copy
     * @param len	number of elements to copy
     * @return		array containing the specified elements
     */
    public boolean[] toArray(int index, int len);

    /**
     * Returns an array containing the specified elements in this list.
     * @see List#toArray(Object[])
     *
     * @param array	the array into which the elements of this list are to be stored, if it is big enough; otherwise, a new array of the same runtime type is allocated for this purpose
     * @param index	index of first element to copy
     * @param len	number of elements to copy
     * @return		array containing the specified elements
     */
    public boolean[] toArray(boolean[] array, int index, int len);

    /**
     * Returns an array containing the specified elements in this list.
     *
     * @param clazz	class for array elements
     * @param index	index of first element to copy
     * @param len	number of elements to copy
     * @return		array containing the specified elements
     */
    public boolean[] toArray(Class clazz, int index, int len);

    /**
     * See {@link Deque#peek}
     */
    public boolean peek();

    /**
     * See {@link Deque#element}
     */
    public boolean element();

    /**
     * See {@link Deque#poll}
     */
    public boolean poll();

    /**
     * See {@link Deque#remove}
     */
    public boolean remove();

    /**
     * See {@link Deque#offer}
     */
    public boolean offer(boolean elem);

    public boolean getFirst();

    public boolean getFirstOrNull();

    /**
     * See {@link Deque#getLast}
     */
    public boolean getLast();

    /**
     * Returns the last element stored in the list.
     * If the list is empty, null is returned.
     *
     * @return	last element stored in the list or null if empty
     */
    public boolean getLastOrNull();

    /**
     * See {@link Deque#addFirst}
     */
    public void addFirst(boolean elem);

    /**
     * See {@link Deque#addLast}
     */
    public void addLast(boolean elem);

    /**
     * See {@link Deque#removeFirst}
     */
    public boolean removeFirst();

    /**
     * See {@link Deque#removeLast}
     */
    public boolean removeLast();

    /**
     * See {@link Deque#offerFirst}
     */
    public boolean offerFirst(boolean elem);

    /**
     * See {@link Deque#offerLast}
     */
    public boolean offerLast(boolean elem);

    /**
     * See {@link Deque#peekFirst}
     */
    public boolean peekFirst();

    /**
     * See {@link Deque#peekLast}
     */
    public boolean peekLast();

    /**
     * See {@link Deque#pollFirst}
     */
    public boolean pollFirst();

    /**
     * See {@link Deque#pollLast}
     */
    public boolean pollLast();

    /**
     * See {@link Deque#pop}
     */
    public boolean pop();

    /**
     * See {@link Deque#push}
     */
    public void push(boolean elem);

    /**
     * See {@link Deque#removeFirstOccurrence}
     */
    public boolean removeFirstOccurrence(boolean elem);

    /**
     * See {@link Deque#removeLastOccurrence}
     */
    public boolean removeLastOccurrence(boolean elem);

    /**
     * Returns specified range of elements from list.
     *
     * @param index index of first element to retrieve
     * @param len   number of elements to retrieve
     * @return      list containing the specified range of elements
     */
    public IIBooleanList getAll(int index, int len);

    /**
     * Removes specified range of elements from list and return them.
     *
     * @param index index of first element to retrieve
     * @param len   number of elements to retrieve
     * @return      list containing the specified range of elements
     */
    public IIBooleanList extract(int index, int len);

    /**
     * Retain specified range of elements from list, the other elements are removed.
     *
     * @param index	index of first element to retain
     * @param len	number of elements to retain
     * @throws 		IndexOutOfBoundsException if the range is invalid
     */
    public void retain(int index, int len);

    /**
     * Remove specified range of elements from list.
     *
     * @param index	index of first element to remove
     * @param len	number of elements to remove
     * @throws 		IndexOutOfBoundsException if the range is invalid
     */
    public void remove(int index, int len);

    /**
     * Adds all of the elements in the specified list into this list.
     *
     * @param list collection containing elements to be added to this list
     * @return <tt>true</tt> if this list changed as a result of the call
     * @throws NullPointerException if the specified list is null
     */
    public boolean addAll(IIBooleanList list);

    /**
     * Inserts all of the elements in the specified list into this
     * list, starting at the specified position.
     * Shifts the element currently at that position (if any) and any
     * subsequent elements to the right (increases their indices).
     *
     * @param index index at which to insert the first element from the
     *              specified collection
     * @param list list containing elements to be inserted into this list
     * @return <tt>true</tt> if this list changed as a result of the call
     * @throws IndexOutOfBoundsException if the index is invalid
     * @throws NullPointerException if the specified collection is null
     */
    public boolean addAll(int index, IIBooleanList list);

    /**
     * Adds all of the elements in the specified collection into this list.
     * The new elements will appear in the list in the order that they
     * are returned by the specified collection's iterator.
     *
     * @param coll collection containing elements to be added to this list
     * @return <tt>true</tt> if this list changed as a result of the call
     * @throws NullPointerException if the specified collection is null
     */
    public boolean addAll(Collection<Boolean> coll);

    /**
     * Inserts all of the elements in the specified collection into this
     * list, starting at the specified position.
     * Shifts the element currently at that position (if any) and any
     * subsequent elements to the right (increases their indices).
     * The new elements will appear in the list in the order that they
     * are returned by the specified collection's iterator.
     *
     * @param index index at which to insert the first element from the
     *              specified collection
     * @param coll collection containing elements to be inserted into this list
     * @return <tt>true</tt> if this list changed as a result of the call
     * @throws IndexOutOfBoundsException if the index is invalid
     * @throws NullPointerException if the specified collection is null
     */
    public boolean addAll(int index, Collection<Boolean> coll);

    /**
     * Adds all specified elements into this list.
     *
     * @param elems elements to be added to this list
     * @return <tt>true</tt> if this list changed as a result of the call
     */
    public boolean addArray(boolean... elems);

    public boolean addArray(boolean[] elems, int offset, int length);

    public boolean addArray(int index, boolean[] elems, int offset, int length);

    /**
     * Inserts the specified elements into this list,
     * starting at the specified position.
     * Shifts the element currently at that position (if any) and any
     * subsequent elements to the right (increases their indices).
     *
     * @param index index at which to insert the first element from the
     *              specified collection
     * @param elems elements to be inserted into this list
     * @return <tt>true</tt> if this list changed as a result of the call
     * @throws IndexOutOfBoundsException if the index is invalid
     */
    public boolean addArray(int index, @SuppressWarnings("unchecked") boolean... elems);

    /**
     * Adds element multiple time to list.
     *
     * @param elem element to be added to this list
     * @return <tt>true</tt> if this list changed as a result of the call
     */
    public boolean addMult(int len, boolean elem);

    /**
     * Inserts element multiple time to list, starting at the specified position.
     * Shifts the element currently at that position (if any) and any
     * subsequent elements to the right (increases their indices).
     *
     * @param index index at which to insert the first element from the
     *              specified collection
     * @param elem element to be inserted into this list
     * @return <tt>true</tt> if this list changed as a result of the call
     * @throws IndexOutOfBoundsException if the index is invalid
     */
    public boolean addMult(int index, int len, boolean elem);

    /**
     * Sets the specified elements.
     *
     * @param index index of first element to set
     * @param list  list with elements to set
     */
    public void setAll(int index, IIBooleanList list);

    /**
     * Sets the specified elements.
     *
     * @param index index of first element to set
     * @param coll  collection with elements to set
     * @throws 		IndexOutOfBoundsException if the range is invalid
     */
    public void setAll(int index, Collection<Boolean> coll);

    /**
     * Sets the specified elements.
     *
     * @param index index of first element to set
     * @param elems	array with elements to set
     * @throws 		IndexOutOfBoundsException if the range is invalid
     */
    public void setArray(int index, boolean... elems);

    public void setArray(int index, boolean[] elems, int offset, int length);

    /**
     * Sets the element multiple times.
     *
     * @param index index of first element to set
     * @param elem	element to set
     */
    public void setMult(int index, int len, boolean elem);

    /**
     * Set or add the specified elements.
     *
     * @param index index of first element to set or add
     * @param list  list with elements to set or add
     */
    public void putAll(int index, IIBooleanList list);

    /**
     * Set or add the specified elements.
     * If the index is smaller than the size of the list, the existing element is replaced.
     * If the index equals the size of the list, the element is added.
     *
     * @param index index of first element to set or add
     * @param coll  collection with elements to set or add
     */
    public void putAll(int index, Collection<Boolean> coll);

    /**
     * Set or add the specified elements.
     * If the index is smaller than the size of the list, the existing element is replaced.
     * If the index equals the size of the list, the element is added.
     *
     * @param index index of first element to set or add
     * @param elems	array with elements to set or add
     */
    public void putArray(int index, boolean... elems);

    /**
     * Set or add the specified element multiple times.
     * If the index is smaller than the size of the list, the existing element is replaced.
     * If the index equals the size of the list, the element is added.
     *
     * @param index index of first element to set or add
     * @param len 	element to set or add
     */
    public void putMult(int index, int len, boolean elem);

    /**
     * Initializes the list so it will afterwards only contain the elements of the collection.
     * The list will grow or shrink as needed.
     *
     * @param list 	list with elements
     * @throws 		IndexOutOfBoundsException if the length is invalid
     */
    public void initAll(IIBooleanList list);

    /**
     * Initializes the list so it will afterwards only contain the elements of the collection.
     * The list will grow or shrink as needed.
     *
     * @param coll 	collection with elements
     * @throws 		IndexOutOfBoundsException if the length is invalid
     */
    public void initAll(Collection<Boolean> coll);

    /**
     * Initializes the list so it will afterwards only contain the elements of the array.
     * The list will grow or shrink as needed.
     *
     * @param elems array with elements
     * @throws 		IndexOutOfBoundsException if the length is invalid
     */
    public void initArray(boolean... elems);

    /**
     * Initializes the list so it will afterwards have a size of
     * <code>len</code> and contain only the element <code>elem</code>.
     * The list will grow or shrink as needed.
     *
     * @param len  	length of list
     * @param elem 	element which the list will contain
     * @throws 		IndexOutOfBoundsException if the length is invalid
     */
    public void initMult(int len, boolean elem);

    /**
     * Replaces the specified range with new elements.
     * This method is very powerful as it offers the functionality of many other methods
     * which are therefore only offered for convenience: <br>
     * - addAll(index, list): replaceAll(index, 0, list) <br>
     * - setAll(index, list): replaceAll(index, list.size(), list) <br>
     * - putAll(index, list): replaceAll(index, -1, list) <br>
     * - initAll(list)      : replaceAll(0, this.size(), list) <br>
     * - remove(index, list): replaceAll(index, list.size(), null) <br>
     *
     * @param index index of first element to replace, use -1 for the position after the last element (this.size())
     * @param len	number of elements to replace, use -1 for getting behavior of putAll()
     * @param coll  collection with elements which replace the old elements, use null if elements should only be removed
     * @throws 		IndexOutOfBoundsException if the range is invalid
     */
    public void replaceAll(int index, int len, Collection<Boolean> coll);

    /**
     * Replaces the specified range with new elements.
     * This method is very powerful as it offers the functionality of many other methods
     * which are therefore only offered for convenience: <br>
     * - addAll(index, list): replaceAll(index, 0, list) <br>
     * - setAll(index, list): replaceAll(index, list.size(), list) <br>
     * - putAll(index, list): replaceAll(index, -1, list) <br>
     * - initAll(list)      : replaceAll(0, this.size(), list) <br>
     * - remove(index, list): replaceAll(index, list.size(), null) <br>
     *
     * @param index index of first element to replace, use -1 for the position after the last element (this.size())
     * @param len	number of elements to replace, use -1 for getting behavior of putAll()
     * @param elems array with elements which replace the old elements, use null if elements should only be removed
     * @throws 		IndexOutOfBoundsException if the range is invalid
     */
    public void replaceArray(int index, int len, boolean... elems);

    /**
     * Replaces the specified range with new elements.
     * This method is very powerful as it offers the functionality of many other methods
     * which are therefore only offered for convenience: <br>
     * - addAll(index, list): replaceAll(index, 0, list) <br>
     * - setAll(index, list): replaceAll(index, list.size(), list) <br>
     * - putAll(index, list): replaceAll(index, -1, list) <br>
     * - initAll(list)      : replaceAll(0, this.size(), list) <br>
     * - remove(index, list): replaceAll(index, list.size(), null) <br>
     *
     * @param index 	index of first element to replace, use -1 for the position after the last element (this.size())
     * @param len		number of elements to replace, use -1 for getting behavior of putAll()
     * @param numElems  number of time element has to be added
     * @param elem  	element to add
     * @throws 			IndexOutOfBoundsException if the range is invalid
     */
    public void replaceMult(int index, int len, int numElems, boolean elem);

    /**
     * Replaces the specified range with new elements.
     * This method is very powerful as it offers the functionality of many other methods
     * which are therefore only offered for convenience: <br>
     * - addAll(index, list): replaceAll(index, 0, list) <br>
     * - setAll(index, list): replaceAll(index, list.size(), list) <br>
     * - putAll(index, list): replaceAll(index, -1, list) <br>
     * - initAll(list)      : replaceAll(0, this.size(), list) <br>
     * - remove(index, list): replaceAll(index, list.size(), null) <br>
     *
     * @param index index of first element to replace, use -1 for the position after the last element (this.size())
     * @param len	number of elements to replace, use -1 for getting behavior of putAll()
     * @param list  list with elements which replace the old elements, use null if elements should only be removed
     * @throws 		IndexOutOfBoundsException if the range is invalid
     */
    public void replaceAll(int index, int len, IIBooleanList list);

    // see java.util.Arrays#fill
    public /**
     * Fill list.
     *
     * @param elem  element used for filling
     */
    void fill(boolean elem);

    /**
     * Copy specified elements.
     * Source and destination ranges may overlap.
     * The size of the list does not change.
     *
     * @param srcIndex	index of first source element to copy
     * @param dstIndex	index of first destination element to copy
     * @param len		number of elements to copy
     * @throws 			IndexOutOfBoundsException if the ranges are invalid
     */
    public void copy(int srcIndex, int dstIndex, int len);

    /**
     * Move specified elements.
     * Source and destination ranges may overlap.
     * The elements which are moved away are set to null, so the size of the list does not change.
     *
     * @param srcIndex	index of first source element to move
     * @param dstIndex	index of first destination element to move
     * @param len		number of elements to move
     * @throws 			IndexOutOfBoundsException if the ranges are invalid
     */
    public void move(int srcIndex, int dstIndex, int len);

    /**
     * Drag specified elements.
     * Source and destination ranges may overlap.
     * The size of the list does not change and it contains the same elements as before, but in changed order.
     *
     * @param srcIndex	index of first source element to move
     * @param dstIndex	index of first destination element to move
     * @param len		number of elements to move
     * @throws 			IndexOutOfBoundsException if the ranges are invalid
     */
    public void drag(int srcIndex, int dstIndex, int len);

    /**
     * Swap the specified elements in the list.
     *
     * @param index1	index of first element in first range to swap
     * @param index2	index of first element in second range to swap
     * @param len		number of elements to swap
     * @throws 			IndexOutOfBoundsException if the ranges are invalid
     */
    public void swap(int index1, int index2, int len);

    /**
     * Reverses the order of all elements in the specified list.
     */
    public void reverse();

    /**
     * Reverses the order of the specified elements in the list.
     *
     * @param index	index of first element to reverse
     * @param len	number of elements to reverse
     * @throws 			IndexOutOfBoundsException if the ranges are invalid
     */
    public void reverse(int index, int len);

    /**
     * Rotate specified elements in the list.
     * The distance argument can be positive or negative:
     * If it is positive, the elements are moved towards the end,
     * if negative, the elements are moved toward the beginning,
     * if distance is 0, the list is not changed.
     *
     * @param distance	distance to move the elements
     */
    public void rotate(int distance);

    /**
     * Rotate specified elements in the list.
     * The distance argument can be positive or negative:
     * If it is positive, the elements are moved towards the end,
     * if negative, the elements are moved toward the beginning,
     * if distance is 0, the list is not changed.
     *
     * @param index		index of first element to rotate
     * @param len		number of elements to rotate
     * @param distance	distance to move the elements
     * @throws 			IndexOutOfBoundsException if the ranges are invalid
     */
    public void rotate(int index, int len, int distance);

    /**
     * Sort elements in the list using the specified comparator.
     *
     * @param comparator	comparator to use for sorting
     * 						(null means the elements natural ordering should be used)
     *
     * @see Arrays#sort
     */
    public void sort();

    /**
     * Sort specified elements in the list using the specified comparator.
     *
     * @param index			index of first element to sort
     * @param len			number of elements to sort
     * @param comparator	comparator to use for sorting
     * 						(null means the elements natural ordering should be used)
     * @throws 				IndexOutOfBoundsException if the range is invalid
     *
     * @see Arrays#sort
     */
    abstract public void sort(int index, int len);

    /**
     *  Searches the specified range for an object using the binary* search algorithm.
     *  <p>
     *  Note that the method is defined to work with an arbitrary type {@literal <K>}.
     *  This allows to search directly for a key field in the object without the need to construct an object containing the key:
     *  <pre>{@code
     *  persons.binarySearch("john", new SearchByName());
     *
     *  class SearchByName implements Comparator<Object> {
     * 	 public int compare(Object o1, Object o2) {
     * 	   String s1 = (o1 instanceof String) ? (String) o1 : ((Name) o1).getName();
     * 	   String s2 = (o2 instanceof String) ? (String) o2 : ((Name) o2).getName();
     * 	   return s1.compareTo(s2);
     * 	 }
     *  }
     *  }</pre>
     *
     *  @param key           the value to be searched for
     *  @param comparator    the comparator by which the list is ordered.
     *                       A <tt>null</tt> value indicates that the elements'
     *                       {@linkplain Comparable natural ordering} should be used.
     *  @return              index of the search key, if it is contained in the array;
     *                       otherwise, <tt>(-(<i>insertion point</i>) - 1)</tt>.  The
     *                       <i>insertion point</i> is defined as the point at which the
     *                       key would be inserted into the array: the index of the first
     *                       element greater than the key, or <tt>a.length</tt> if all
     *                       elements in the array are less than the specified key.  Note
     *                       that this guarantees that the return value will be &gt;= 0 if
     *                       and only if the key is found.
     *
     *  @see Arrays#binarySearch
     */
    public int binarySearch(boolean key);

    /**
     *  Searches the specified range for an object using the binary search algorithm.
     *  <p>
     *  Note that the method is defined to work with an arbitrary type {@literal <K>}.
     *  This allows to search directly for a key field in the object without the need to construct an object containing the key:
     *  <pre>{@code
     *  persons.binarySearch("john", new SearchByName());
     *
     *  class SearchByName implements Comparator<Object> {
     * 	 public int compare(Object o1, Object o2) {
     * 	   String s1 = (o1 instanceof String) ? (String) o1 : ((Name) o1).getName();
     * 	   String s2 = (o2 instanceof String) ? (String) o2 : ((Name) o2).getName();
     * 	   return s1.compareTo(s2);
     * 	 }
     *  }
     *  }/</pre>
     *
     *  @param index         index of first element to search
     *  @param len           number of elements to search
     *  @param key           the value to be searched for
     *  @param comparator    the comparator by which the list is ordered.
     *                       A <tt>null</tt> value indicates that the elements'
     *                       {@linkplain Comparable natural ordering} should be used.
     *  @return              index of the search key, if it is contained in the array;
     *                       otherwise, <tt>(-(<i>insertion point</i>) - 1)</tt>.  The
     *                       <i>insertion point</i> is defined as the point at which the
     *                       key would be inserted into the array: the index of the first
     *                       element greater than the key, or <tt>a.length</tt> if all
     *                       elements in the array are less than the specified key.  Note
     *                       that this guarantees that the return value will be &gt;= 0 if
     *                       and only if the key is found.
     *  @throws 				IndexOutOfBoundsException if the range is invalid
     *
     *  @see Arrays#binarySearch
     */
    abstract public int binarySearch(int index, int len, boolean key);
    // --- End class ListIter ---
}
