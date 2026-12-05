(ns aoc.day05
  (:require
   [clojure.string :as str]
   [clojure.test :refer [deftest is]]))

;; parse a button into a fn number -> number
(defn dispatch [btn]
  (condp re-matches btn
    #"\[oct\]" #(parse-long (Long/toOctalString %))
    #"\[bksp\]" #(quot % 10)
    #"\[(\d+)->(\d+)\]" :>> (fn [[_ a b]] #(parse-long (str/replace (str %) a b))) ;; replace
    #"\[\/(\d+)\]" :>> (fn [[_ a]] #(quot % (parse-long a))) ;; divide
    #"\[\*(\d+)\]" :>> (fn [[_ a]] #(* % (parse-long a))) ;; multiply
    #"\[(\d+)\]" :>> (fn [[_ a]] #(parse-long (str % a))))) ;; append

(defn step [button-fns values]
  (into values (for [b button-fns v values] (b v))))

(defn clamped-step [button-fns values]
  (into values (for [b button-fns v values]
                 (let [pressed (b v)]
                   (if (> pressed 9999) v pressed)))))

(defn part1 [input]
  (let [button-fns (mapv dispatch (str/split input #"\s+"))]
    (->> #{0}
         (iterate (partial step button-fns))
         (drop 3)
         first
         (reduce +))))

(defn part2 [input]
  (let [button-fns (mapv dispatch (str/split input #"\s+"))]
    (loop [values #{0}]
      (let [new-values (clamped-step button-fns values)]
        (if (= (count new-values) (count values))
          (reduce + values)
          (recur new-values))))))

(deftest part1-test
  (is (= 4268 (part1 "[9] [*9] [/2] [1->9] [oct] [bksp]
"))))

(deftest part2-test
  (is (= 35332647 (part2 "[9] [*9] [/2] [1->9] [oct] [bksp]
"))))