<template>
  <div class="love-tree">
    <div class="tree-canvas" ref="treeCanvas">
      <!-- Seed Stage -->
      <div v-if="stage === 0" class="stage-seed">
        <div class="seed"></div>
        <div class="soil"></div>
        <div class="water-drops">
          <span v-for="i in 3" :key="i" class="drop" :style="{ animationDelay: i * 0.6 + 's' }">💧</span>
        </div>
      </div>

      <!-- Sprout Stage -->
      <div v-if="stage === 1" class="stage-sprout">
        <div class="stem stem-1"></div>
        <div class="leaf leaf-left"></div>
        <div class="leaf leaf-right"></div>
        <div class="soil"></div>
      </div>

      <!-- Growing Stage -->
      <div v-if="stage === 2" class="stage-growing">
        <div class="trunk"></div>
        <div class="branch branch-l1"></div>
        <div class="branch branch-r1"></div>
        <div class="branch branch-l2"></div>
        <div class="branch branch-r2"></div>
        <div class="leaf-cluster" v-for="i in 8" :key="i"
             :style="getLeafStyle(i)"></div>
        <div class="soil"></div>
      </div>

      <!-- Blooming Stage -->
      <div v-if="stage === 3" class="stage-blooming">
        <div class="trunk large"></div>
        <div class="branch branch-l1"></div>
        <div class="branch branch-r1"></div>
        <div class="branch branch-l2"></div>
        <div class="branch branch-r2"></div>
        <div class="branch branch-l3"></div>
        <div class="branch branch-r3"></div>
        <div class="leaf-cluster" v-for="i in 14" :key="i"
             :style="getLeafStyle(i)"></div>
        <div class="blossom" v-for="b in 8" :key="'b'+b"
             :style="getBlossomStyle(b)">🌸</div>
        <div class="sparkle" v-for="s in 6" :key="'s'+s"
             :style="getSparkleStyle(s)">✨</div>
        <div class="soil"></div>
      </div>

      <!-- Fruit Stage -->
      <div v-if="stage === 4" class="stage-fruit">
        <div class="trunk large"></div>
        <div class="branch branch-l1"></div>
        <div class="branch branch-r1"></div>
        <div class="branch branch-l2"></div>
        <div class="branch branch-r2"></div>
        <div class="branch branch-l3"></div>
        <div class="branch branch-r3"></div>
        <div class="leaf-cluster" v-for="i in 18" :key="i"
             :style="getLeafStyle(i)"></div>
        <div class="blossom" v-for="b in 12" :key="'b'+b"
             :style="getBlossomStyle(b)">🌸</div>
        <div class="fruit" v-for="f in 5" :key="'f'+f"
             :style="getFruitStyle(f)">❤️</div>
        <div class="sparkle" v-for="s in 10" :key="'s'+s"
             :style="getSparkleStyle(s)">✨</div>
        <div class="soil"></div>
      </div>
    </div>

    <div class="tree-info">
      <el-tag :color="treeColor" effect="dark" size="medium" class="stage-tag">
        {{ stageName }}
      </el-tag>
      <div class="stats-row">
        <div class="stat-item" v-for="s in statsList" :key="s.label">
          <span class="stat-num">{{ s.value }}</span>
          <span class="stat-desc">{{ s.label }}</span>
        </div>
      </div>
      <div v-if="nextMilestone > 0" class="milestone">
        <span class="milestone-text">距离下一阶段 <strong>{{ nextMilestoneName }}</strong> 还需</span>
        <span class="milestone-count">{{ nextMilestone }}</span>
        <span class="milestone-text">个瞬间</span>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: 'LoveTree',
  props: {
    stage: { type: Number, default: 0 },
    stageName: { type: String, default: '种子' },
    treeColor: { type: String, default: '#8B4513' },
    totalMoments: { type: Number, default: 0 },
    totalLetters: { type: Number, default: 0 },
    totalPhotos: { type: Number, default: 0 },
    totalWishes: { type: Number, default: 0 },
    wishDoneCount: { type: Number, default: 0 },
    togetherDays: { type: Number, default: 0 },
    nextMilestone: { type: Number, default: 0 },
    nextMilestoneName: { type: String, default: '' }
  },
  computed: {
    statsList() {
      return [
        { value: this.totalMoments, label: '瞬间' },
        { value: this.totalLetters, label: '情书' },
        { value: this.totalPhotos, label: '照片' },
        { value: this.wishDoneCount + '/' + this.totalWishes, label: '心愿' }
      ]
    }
  },
  methods: {
    getLeafStyle(i) {
      const angle = (i / 18) * 360
      const dist = 30 + Math.random() * 60
      return {
        left: (50 + Math.cos(angle * Math.PI / 180) * dist / 2) + '%',
        top: (20 + Math.sin(angle * Math.PI / 180) * dist / 2) + '%',
        transform: `rotate(${angle}deg)`,
        animationDelay: (i * 0.15) + 's'
      }
    },
    getBlossomStyle(i) {
      const angle = (i / 12) * 360 + 30
      const dist = 25 + i * 4
      return {
        left: (50 + Math.cos(angle * Math.PI / 180) * dist / 2) + '%',
        top: (20 + Math.sin(angle * Math.PI / 180) * dist / 2) + '%',
        animationDelay: (i * 0.2) + 's'
      }
    },
    getFruitStyle(i) {
      const angle = (i / 5) * 280 + 40
      const dist = 20 + i * 6
      return {
        left: (50 + Math.cos(angle * Math.PI / 180) * dist / 2) + '%',
        top: (25 + Math.sin(angle * Math.PI / 180) * dist / 2) + '%',
        animationDelay: (i * 0.35) + 's'
      }
    },
    getSparkleStyle(i) {
      return {
        left: (10 + Math.random() * 80) + '%',
        top: (5 + Math.random() * 70) + '%',
        animationDelay: (i * 0.4) + 's',
        fontSize: (10 + Math.random() * 8) + 'px'
      }
    }
  }
}
</script>

<style scoped lang="scss">
.love-tree {
  text-align: center;

  .tree-canvas {
    height: 280px;
    position: relative;
    overflow: hidden;

    // Seed
    .stage-seed {
      .seed {
        position: absolute;
        bottom: 40px;
        left: 50%;
        transform: translateX(-50%);
        width: 30px;
        height: 36px;
        background: radial-gradient(circle at 60% 40%, #A0522D, #6B3410);
        border-radius: 50% 50% 45% 45%;
        animation: seedBounce 2s ease-in-out infinite;
      }
      .water-drops {
        position: absolute;
        bottom: 50px;
        left: 50%;
        .drop {
          position: absolute;
          font-size: 14px;
          animation: waterDrop 1.8s ease-in infinite;
          opacity: 0;
        }
      }
    }

    // Sprout
    .stage-sprout {
      .stem-1 {
        position: absolute;
        bottom: 35px;
        left: 50%;
        transform: translateX(-50%);
        width: 3px;
        height: 50px;
        background: linear-gradient(to top, #228B22, #90EE90);
        border-radius: 3px;
      }
      .leaf {
        position: absolute;
        width: 18px;
        height: 10px;
        background: #2ECC71;
        border-radius: 0 100% 0 100%;
        &-left { bottom: 65px; left: calc(50% - 18px); transform: rotate(-30deg); }
        &-right { bottom: 60px; right: calc(50% - 18px); transform: rotate(30deg) scaleX(-1); }
      }
    }

    // Growing
    .stage-growing {
      .trunk {
        position: absolute;
        bottom: 30px;
        left: 50%;
        transform: translateX(-50%);
        width: 8px;
        height: 80px;
        background: linear-gradient(to top, #8B4513, #A0522D);
        border-radius: 4px;
        animation: sway 4s ease-in-out infinite;
      }
      .branch {
        position: absolute;
        height: 4px;
        background: #A0522D;
        border-radius: 2px;
        transform-origin: left center;
        &-l1 { bottom: 85px; left: calc(50% - 30px); width: 35px; transform: rotate(-30deg); }
        &-r1 { bottom: 80px; left: 50%; width: 35px; transform: rotate(25deg); }
        &-l2 { bottom: 100px; left: calc(50% - 40px); width: 40px; transform: rotate(-40deg); }
        &-r2 { bottom: 95px; left: 50%; width: 40px; transform: rotate(35deg); }
      }
      .leaf-cluster {
        position: absolute;
        width: 14px;
        height: 14px;
        background: radial-gradient(circle at 30% 30%, #2ECC71, #27AE60);
        border-radius: 70% 0 70% 0;
        animation: leafRustle 3s ease-in-out infinite;
      }
    }

    // Blooming
    .stage-blooming {
      .trunk.large {
        position: absolute;
        bottom: 25px;
        left: 50%;
        transform: translateX(-50%);
        width: 12px;
        height: 100px;
        background: linear-gradient(to top, #6B3410, #8B4513, #A0522D);
        border-radius: 6px;
        animation: sway 4s ease-in-out infinite;
      }
      .branch {
        position: absolute;
        height: 4px;
        background: #A0522D;
        border-radius: 2px;
        transform-origin: left center;
        &-l1 { bottom: 95px; left: calc(50% - 35px); width: 40px; transform: rotate(-30deg); }
        &-r1 { bottom: 90px; left: 50%; width: 40px; transform: rotate(25deg); }
        &-l2 { bottom: 110px; left: calc(50% - 50px); width: 50px; transform: rotate(-40deg); }
        &-r2 { bottom: 105px; left: 50%; width: 50px; transform: rotate(35deg); }
        &-l3 { bottom: 120px; left: calc(50% - 55px); width: 55px; transform: rotate(-50deg); }
        &-r3 { bottom: 118px; left: 50%; width: 55px; transform: rotate(45deg); }
      }
      .leaf-cluster {
        position: absolute;
        width: 14px;
        height: 14px;
        background: radial-gradient(circle at 30% 30%, #2ECC71, #27AE60);
        border-radius: 70% 0 70% 0;
        animation: leafRustle 3s ease-in-out infinite;
      }
      .blossom {
        position: absolute;
        font-size: 14px;
        animation: blossomFloat 2.5s ease-in-out infinite;
        filter: drop-shadow(0 0 3px rgba(255, 107, 157, 0.4));
      }
      .sparkle {
        position: absolute;
        animation: sparkle 2s ease-in-out infinite;
      }
    }

    // Fruit
    .stage-fruit {
      .trunk.large {
        position: absolute;
        bottom: 20px;
        left: 50%;
        transform: translateX(-50%);
        width: 14px;
        height: 110px;
        background: linear-gradient(to top, #5C2E0B, #8B4513, #A0522D);
        border-radius: 7px;
        animation: sway 4s ease-in-out infinite;
      }
      .branch {
        position: absolute;
        height: 5px;
        background: #A0522D;
        border-radius: 3px;
        transform-origin: left center;
        &-l1 { bottom: 100px; left: calc(50% - 40px); width: 45px; transform: rotate(-30deg); }
        &-r1 { bottom: 95px; left: 50%; width: 45px; transform: rotate(25deg); }
        &-l2 { bottom: 115px; left: calc(50% - 55px); width: 55px; transform: rotate(-40deg); }
        &-r2 { bottom: 110px; left: 50%; width: 55px; transform: rotate(35deg); }
        &-l3 { bottom: 128px; left: calc(50% - 60px); width: 60px; transform: rotate(-50deg); }
        &-r3 { bottom: 125px; left: 50%; width: 60px; transform: rotate(45deg); }
      }
      .leaf-cluster {
        position: absolute;
        width: 16px;
        height: 16px;
        background: radial-gradient(circle at 30% 30%, #2ECC71, #229954);
        border-radius: 70% 0 70% 0;
        animation: leafRustle 3s ease-in-out infinite;
      }
      .blossom {
        position: absolute;
        font-size: 16px;
        animation: blossomFloat 2.5s ease-in-out infinite;
      }
      .fruit {
        position: absolute;
        font-size: 18px;
        animation: fruitBounce 2s ease-in-out infinite;
        filter: drop-shadow(0 0 4px rgba(255, 71, 87, 0.5));
      }
      .sparkle {
        position: absolute;
        animation: sparkle 2s ease-in-out infinite;
      }
    }

    .soil {
      position: absolute;
      bottom: 0;
      left: 0;
      right: 0;
      height: 30px;
      background: linear-gradient(to top, #DEB887, #F5DEB3);
      border-radius: 0 0 20px 20px;
    }
  }

  .tree-info {
    padding: 16px 20px;

    .stage-tag {
      font-size: 14px;
      padding: 6px 20px;
      border-radius: 20px;
      border: none;
    }

    .stats-row {
      display: flex;
      justify-content: center;
      gap: 32px;
      margin: 20px 0;

      .stat-item {
        display: flex;
        flex-direction: column;
        align-items: center;

        .stat-num {
          font-size: 24px;
          font-weight: 700;
          color: #2C3E50;
        }

        .stat-desc {
          font-size: 12px;
          color: #95A5A6;
          margin-top: 2px;
        }
      }
    }

    .milestone {
      margin-top: 16px;
      padding: 12px 20px;
      background: linear-gradient(135deg, #FFF5F7, #FFEEF2);
      border-radius: 12px;

      &-text {
        font-size: 13px;
        color: #666;
        strong { color: #FF6B9D; }
      }

      &-count {
        display: inline-block;
        font-size: 28px;
        font-weight: 700;
        color: #FF4757;
        margin: 0 4px;
        min-width: 30px;
      }
    }
  }
}

@keyframes seedBounce {
  0%, 100% { transform: translateX(-50%) translateY(0); }
  50% { transform: translateX(-50%) translateY(-8px); }
}

@keyframes waterDrop {
  0% { opacity: 0; transform: translateY(0); }
  50% { opacity: 1; }
  100% { opacity: 0; transform: translateY(-30px); }
}

@keyframes sway {
  0%, 100% { transform: translateX(-50%) rotate(0deg); }
  25% { transform: translateX(-50%) rotate(1deg); }
  75% { transform: translateX(-50%) rotate(-1deg); }
}

@keyframes leafRustle {
  0%, 100% { transform: rotate(0deg); }
  50% { transform: rotate(8deg); }
}

@keyframes blossomFloat {
  0%, 100% { transform: translateY(0) scale(1); }
  50% { transform: translateY(-6px) scale(1.1); }
}

@keyframes fruitBounce {
  0%, 100% { transform: translateY(0); }
  30% { transform: translateY(-10px) scale(1.15); }
  50% { transform: translateY(0) scale(1); }
  70% { transform: translateY(-5px) scale(1.08); }
}

@keyframes sparkle {
  0%, 100% { opacity: 0; transform: scale(0) rotate(0deg); }
  50% { opacity: 0.9; transform: scale(1) rotate(180deg); }
}
</style>
