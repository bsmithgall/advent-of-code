(ns aoc.day09
  (:require
   [aoc.grid :as grid]
   [clojure.test :refer [deftest is]]))

;; rewrote this to do union-find for part2, part1 was done with a naive solver
;; got llm help for this one

(def shapes
  {\| #{:up :down}
   \- #{:left :right}
   \F #{:down :right}
   \7 #{:down :left}
   \L #{:up :right}
   \J #{:up :left}})

(def shape-score {\| 2 \- 3 \F 5 \7 7 \L 11 \J 13})

(def dirs (keys grid/offsets))

(defn edge [a b] #{a b})

(defn dir-between [a b]
  (first (for [dir dirs
               :when (= b (grid/move a dir))]
           dir)))

(defn init-state [grid loop-rule?]
  (let [cells (into {} (for [[coord ch] (:cells grid) :when (not= ch \#)] [coord ch]))
        coords (keys cells)]
    {:cells cells
     :total (count cells)
     :loop-rule? loop-rule?
     :edges {}
     :parent (into {} (for [coord coords] [coord coord]))
     :partner (into {} (for [coord coords] [coord coord]))
     :size (into {} (for [coord coords] [coord 1]))
     :queue (set coords)
     :bad false}))

(defn edge-state [state coord dir]
  (let [neighbor (grid/move coord dir)]
    (if (contains? (:cells state) neighbor)
      (get-in state [:edges (edge coord neighbor)] :unknown)
      :off)))

(declare set-edge)

(defn find-root [state x]
  (let [parent (get-in state [:parent x])]
    (if (= parent x) x (recur state parent))))

(defn group-size [state a b] (+ (get-in state [:size a]) (get-in state [:size b])))

(defn union [state a b]
  (let [root-a (find-root state a)
        root-b (find-root state b)
        end-a (get-in state [:partner a])
        end-b (get-in state [:partner b])
        new-size (group-size state root-a root-b)]
    (-> state
        (assoc-in [:parent root-a] root-b)
        (assoc-in [:size root-b] new-size)
        (assoc-in [:partner end-a] end-b)
        (assoc-in [:partner end-b] end-a))))

(defn connect [state a b]
  (let [root-a (find-root state a)
        root-b (find-root state b)
        end-a (get-in state [:partner a])
        end-b (get-in state [:partner b])
        size (group-size state root-a root-b)]
    (if (= root-a root-b)
      (if (= (get-in state [:size root-a]) (:total state)) state (assoc state :bad true))
      (let [merged (union state a b)
            dir (dir-between end-a end-b)]
        (if (and dir
                 (= :unknown (edge-state merged end-a dir))
                 (< size (:total state)))
          (set-edge merged end-a dir :off)
          merged)))))

(defn on-connect [state a b]
  (if (:loop-rule? state)
    (connect state a b)
    state))

(defn set-edge [state coord dir value]
  (let [neighbor (grid/move coord dir)
        current (edge-state state coord dir)]
    (cond
      (= current value) state
      (not= current :unknown) (assoc state :bad true)
      :else
      (let [updated (-> state
                        (assoc-in [:edges (edge coord neighbor)] value)
                        (update :queue conj coord neighbor))]
        (if (= value :on)
          (on-connect updated coord neighbor)
          updated)))))

(defn set-edges [state coord directions value]
  (reduce (fn [state dir] (set-edge state coord dir value))
          state
          directions))

(defn apply-cell-rule [state coord]
  (let [edge-states (map (fn [dir] (edge-state state coord dir)) dirs)
        ons (count (filter (fn [s] (= s :on)) edge-states))
        offs (count (filter (fn [s] (= s :off)) edge-states))
        unknowns (filter (fn [dir] (= :unknown (edge-state state coord dir))) dirs)]
    (cond
      (or (> ons 2) (> offs 2)) (assoc state :bad true)
      (= ons 2) (set-edges state coord unknowns :off)
      (= offs 2) (set-edges state coord unknowns :on)
      :else state)))

(defn seed-cell [state coord ch]
  (if (= ch \.)
    state
    (let [shape-dirs (shapes ch)
          on-dirs (filter (fn [dir] (contains? shape-dirs dir)) dirs)
          off-dirs (remove (fn [dir] (contains? shape-dirs dir)) dirs)]
      (-> state
          (set-edges coord on-dirs :on)
          (set-edges coord off-dirs :off)))))

(defn seed [state]
  (reduce (fn [state [coord ch]] (seed-cell state coord ch))
          state
          (:cells state)))

(defn propagate [state]
  (loop [state state]
    (if (or (:bad state) (empty? (:queue state)))
      state
      (let [coord (first (:queue state))
            popped (update state :queue disj coord)]
        (recur (apply-cell-rule popped coord))))))

(defn shape-at [state coord]
  (let [on-dirs (set (filter (fn [dir] (= :on (edge-state state coord dir))) dirs))]
    (first (for [[shape shape-dirs] shapes
                 :when (= shape-dirs on-dirs)]
             shape))))

(defn score [state]
  (reduce + (for [[r c] (keys (:cells state))
                  :let [shape (shape-at state [r c])]
                  :when shape]
              (* (+ 1 r (* 1000 c)) (shape-score shape)))))

(defn solve
  ([input] (solve input false))
  ([input loop-rule?]
   (let [grid (grid/parse-grid input)
         state (init-state grid loop-rule?)
         seeded (seed state)
         solved (propagate seeded)]
     (score solved))))

(defn part1 [input] (solve input))

(defn part2 [input] (solve input true))

(def sample "..........
.|.F..|...
..|....-..
...L.F-..J
L...#...-.
.....-...|
..7#L..|..
|.........
..||..-.-.
..........
")

(deftest part1-test
  (is (= 1853455 (part1 sample))))

(deftest part2-test
  (is (= 2663193 (part2 sample))))
