const { merge } = require('webpack-merge');
const common = require('./webpack.common.js');

module.exports = merge(common, {
  mode: 'production',
  devtool: 'source-map',
  output: {
    ...common.output,
    library: 'sub-app-dashboard',
    libraryTarget: 'umd',
    globalObject: 'window'
  }
});
