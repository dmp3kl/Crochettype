import type { CapacitorConfig } from '@capacitor/cli';

const config: CapacitorConfig = {
  appId: 'com.crochetdroid.app',
  appName: 'CrochetDroid',
  webDir: 'dist',
  android: {
    backgroundColor: '#FBF7F0',
    allowMixedContent: false
  }
};

export default config;
