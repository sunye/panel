import { defineConfig } from 'eslint-define-config';
import typescriptParser from '@typescript-eslint/parser';
import typescriptPlugin from '@typescript-eslint/eslint-plugin';

export default defineConfig([
    // {
    //     languageOptions: {
    //         parser: typescriptParser,
    //         globals: {},
    //     },
    //     plugins: {
    //         '@typescript-eslint': typescriptPlugin,
    //     },
    //     rules: {
    //         '@typescript-eslint/no-unused-vars': 'warn',
    //         '@typescript-eslint/interface-name-prefix': 'off',
    //         '@typescript-eslint/explicit-function-return-type': 'off',
    //         '@typescript-eslint/explicit-module-boundary-types': 'off',
    //         '@typescript-eslint/no-explicit-any': 'off'
    //     },
    // },
    {
        languageOptions: {
            parser: typescriptParser,
            globals: {},
        },
        plugins: {
            '@typescript-eslint': typescriptPlugin,
        },
        rules: {
            '@typescript-eslint/no-explicit-any': 'warn',
            '@typescript-eslint/no-unused-vars': 'warn',
            'no-console': 'warn',
            'no-empty': 'warn',
            '@typescript-eslint/explicit-function-return-type': 'warn',
            'no-unused-vars': 'warn',
        },
    },
    {
      files: ['src/app/**/*.ts'],
      rules: {},
    }
]);
