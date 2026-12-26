package me.g255.arc.client.utils;

import java.util.Comparator;
import java.util.function.Function;
import java.util.stream.Stream;
import me.g255.arc.client.model.config.ValueKey;

public class ModulesUtils {
   public static boolean prevIsConfig;

   public static Stream createConfig(Stream stream2, Function function2) {
      final Function function3 = function2;
      Function function4 = new Function() {
         @Override
         public Object apply(Object function2) {
            return ModulesUtils.createValue14(function3, function2);
         }
      };
      Stream value156 = stream2.map(function4);
      function4 = new Function() {
         @Override
         public Object apply(Object function2) {
            return ((ValueKey)function2).getKey();
         }
      };
      value156 = value156;
      Comparator comparator = Comparator.comparing(function4);
      value156 = value156.sorted(comparator);
      function4 = new Function() {
         @Override
         public Object apply(Object function2) {
            return ((ValueKey)function2).value();
         }
      };
      return value156.map(function4);
   }

   static ValueKey createValue14(Function function2, Object value157) {
      Comparable comparable = (Comparable)function2.apply(value157);
      return new ValueKey(value157, comparable);
   }
}
