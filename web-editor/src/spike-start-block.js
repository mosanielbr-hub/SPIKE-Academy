import * as ScratchBlocks from '@scratch/scratch-blocks';

// Mantém o tipo nativo event_whenflagclicked para preservar XMLs, validações
// das lições e programas já salvos, mas reproduz o evento de inicialização do
// LEGO SPIKE: chapéu amarelo com ícone de play e texto próprio.
const playIcon = 'data:image/svg+xml;charset=utf-8,' + encodeURIComponent(
  '<svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 16 16"><path fill="#fff" d="M4 2.1v11.8L14 8z"/></svg>'
);

ScratchBlocks.Blocks.event_whenflagclicked = {
  init() {
    this.appendDummyInput()
      .appendField(new ScratchBlocks.FieldImage(playIcon, 16, 16, '▶'))
      .appendField('quando o programa iniciar');
    this.setNextStatement(true, null);
    this.setColour('#F2C500');
    this.hat = 'cap';
  }
};
