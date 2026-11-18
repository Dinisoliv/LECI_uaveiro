
package semantic;

public class ListType extends Type {

   private final Type elementType;

   public ListType(Type elementType) {

      super("list");

      this.elementType = elementType;
   }

   public Type elementType() {
      return elementType;
   }

   @Override
   public boolean subtype(Type other) {

      if (!(other instanceof ListType l))
         return false;

      return elementType.subtype(
         l.elementType()
      );
   }
}

